/**
 * Freelance Marketplace Platform - Frontend Application Logic
 * Vanilla JavaScript communicating with Javalin REST API.
 */

const API_BASE = "/api";

const app = {
  currentUser: null,
  currentProject: null,
  activeView: "explore",

  async init() {
    await this.fetchCurrentUser();
    this.loadProjects();
    this.loadStats();
  },

  // --- Network Helpers ---
  async api(endpoint, options = {}) {
    options.headers = options.headers || {};
    options.headers["Content-Type"] = "application/json";

    const res = await fetch(API_BASE + endpoint, options);
    let data = null;
    const contentType = res.headers.get("content-type");
    if (contentType && contentType.includes("application/json")) {
      data = await res.json();
    }

    if (!res.ok) {
      const errorMsg = (data && data.error) ? data.error : ("HTTP Error " + res.status);
      throw new Error(errorMsg);
    }
    return data;
  },

  showToast(msg) {
    const toast = document.getElementById("toastMessage");
    toast.textContent = msg;
    toast.style.display = "block";
    setTimeout(() => { toast.style.display = "none"; }, 3500);
  },

  // --- Auth & Session ---
  async fetchCurrentUser() {
    try {
      const data = await this.api("/auth/me");
      this.currentUser = data.user;
      this.currentUser.summary = data.summary;
      this.currentUser.permissions = data.permissions;
      this.renderAuthState();
    } catch (e) {
      this.currentUser = null;
      this.renderAuthState();
    }
  },

  renderAuthState() {
    const guestEl = document.getElementById("authGuest");
    const userEl = document.getElementById("authUser");
    const navDash = document.getElementById("navDashboard");
    const navAdmin = document.getElementById("navAdmin");
    const btnCreateTop = document.getElementById("btnCreateProjectTop");

    if (this.currentUser) {
      guestEl.style.display = "none";
      userEl.style.display = "flex";
      document.getElementById("navUserName").textContent = this.currentUser.fullName;
      const roleBadge = document.getElementById("navUserRole");
      roleBadge.textContent = this.currentUser.role;
      roleBadge.className = "role-chip " + this.currentUser.role;

      navDash.style.display = "inline-block";
      if (this.currentUser.role === "ADMIN") {
        navAdmin.style.display = "inline-block";
      } else {
        navAdmin.style.display = "none";
      }

      if (this.currentUser.role === "CLIENT") {
        btnCreateTop.style.display = "inline-block";
      } else {
        btnCreateTop.style.display = "none";
      }
    } else {
      guestEl.style.display = "flex";
      userEl.style.display = "none";
      navDash.style.display = "none";
      navAdmin.style.display = "none";
      btnCreateTop.style.display = "none";
    }
  },

  async handleLogin(e) {
    e.preventDefault();
    const u = document.getElementById("loginUsername").value;
    const p = document.getElementById("loginPassword").value;
    try {
      await this.api("/auth/login", {
        method: "POST",
        body: JSON.stringify({ username: u, password: p })
      });
      this.closeModal("loginModal");
      this.showToast("Signed in successfully!");
      await this.fetchCurrentUser();
      this.loadProjects();
    } catch (err) {
      alert("Login Error: " + err.message);
    }
  },

  async handleRegister(e) {
    e.preventDefault();
    const role = document.getElementById("regRole").value;
    const fullName = document.getElementById("regFullName").value;
    const email = document.getElementById("regEmail").value;
    const username = document.getElementById("regUsername").value;
    const password = document.getElementById("regPassword").value;

    try {
      await this.api("/auth/register", {
        method: "POST",
        body: JSON.stringify({ role, fullName, email, username, password })
      });
      this.closeModal("registerModal");
      this.showToast("Account created successfully!");
      await this.fetchCurrentUser();
      this.loadProjects();
    } catch (err) {
      alert("Registration Error: " + err.message);
    }
  },

  async demoLogin(username, password) {
    try {
      await this.api("/auth/login", {
        method: "POST",
        body: JSON.stringify({ username, password })
      });
      this.showToast("Switched demo user to: " + username);
      await this.fetchCurrentUser();
      this.loadProjects();
      if (this.activeView === "dashboard") {
        this.renderDashboard();
      } else if (this.activeView === "admin") {
        this.loadAdminData();
      }
    } catch (err) {
      alert("Demo Login failed: " + err.message);
    }
  },

  async logout() {
    try {
      await this.api("/auth/logout", { method: "POST" });
    } catch (ignored) {}
    this.currentUser = null;
    this.renderAuthState();
    this.showView("explore");
    this.loadProjects();
    this.showToast("Signed out.");
  },

  // --- View Navigation ---
  showView(viewName) {
    this.activeView = viewName;
    document.querySelectorAll(".nav-btn").forEach(b => b.classList.remove("active"));
    document.querySelectorAll("main > section").forEach(s => s.style.display = "none");

    const hero = document.getElementById("heroSection");
    if (viewName === "explore") {
      hero.style.display = "block";
      document.getElementById("navExplore").classList.add("active");
      document.getElementById("viewExplore").style.display = "block";
      this.loadProjects();
    } else if (viewName === "dashboard") {
      hero.style.display = "none";
      document.getElementById("navDashboard").classList.add("active");
      document.getElementById("viewDashboard").style.display = "block";
      this.renderDashboard();
    } else if (viewName === "stats") {
      hero.style.display = "block";
      document.getElementById("navStats").classList.add("active");
      document.getElementById("viewStats").style.display = "block";
      this.loadStats();
    } else if (viewName === "admin") {
      hero.style.display = "none";
      document.getElementById("navAdmin").classList.add("active");
      document.getElementById("viewAdmin").style.display = "block";
      this.loadAdminData();
    }
  },

  // --- Project Search & Listing ---
  async loadProjects() {
    const q = document.getElementById("searchKeyword").value.trim();
    const cat = document.getElementById("filterCategory").value;
    const minB = document.getElementById("filterMinBudget").value.trim();
    const maxB = document.getElementById("filterMaxBudget").value.trim();

    let query = [];
    if (q) query.push("q=" + encodeURIComponent(q));
    if (cat) query.push("category=" + encodeURIComponent(cat));
    if (minB) query.push("minBudget=" + encodeURIComponent(minB));
    if (maxB) query.push("maxBudget=" + encodeURIComponent(maxB));

    const url = "/projects" + (query.length > 0 ? "?" + query.join("&") : "");
    try {
      const list = await this.api(url);
      this.renderProjects(list);
    } catch (err) {
      console.error(err);
    }
  },

  renderProjects(projects) {
    const container = document.getElementById("projectsContainer");
    if (!projects || projects.length === 0) {
      container.innerHTML = `<p style="grid-column: 1/-1; color: var(--gray); text-align: center; padding: 2rem;">No matching projects found.</p>`;
      return;
    }

    container.innerHTML = projects.map(p => {
      const skillsHtml = (p.skillsRequired || []).map(s => `<span class="skill-tag">${s}</span>`).join("");
      const matchBadge = (p.skillMatchScore > 0) 
        ? `<span class="skill-tag skill-match-tag">🎯 ${Math.round(p.skillMatchScore)}% Skill Match</span>` 
        : "";

      return `
        <div class="project-card">
          <div class="project-header">
            <div>
              <span class="project-category">${p.category}</span>
              <h3 class="project-title" style="margin-top: 0.35rem;">${p.title}</h3>
            </div>
            <span class="status-badge ${p.status}">${p.status.replace("_", " ")}</span>
          </div>

          <p class="project-desc">${p.description}</p>

          <div class="project-skills">
            ${skillsHtml}
            ${matchBadge}
          </div>

          <div class="project-footer">
            <div>
              <span class="budget-val">$${p.budget.toFixed(2)}</span>
              <div style="font-size: 0.75rem; color: var(--gray);">Client: ${p.clientName}</div>
            </div>
            <button class="btn btn-outline btn-sm" onclick="app.openProjectDetails(${p.id})">Details & Bids &rarr;</button>
          </div>
        </div>
      `;
    }).join("");
  },

  // --- Project Details Modal ---
  async openProjectDetails(projectId) {
    try {
      const p = await this.api("/projects/" + projectId);
      this.currentProject = p;

      document.getElementById("modalProjectTitle").textContent = p.title;
      document.getElementById("modalProjectCategory").textContent = p.category;
      const statusBadge = document.getElementById("modalProjectStatus");
      statusBadge.textContent = p.status.replace("_", " ");
      statusBadge.className = "status-badge " + p.status;
      document.getElementById("modalProjectClient").textContent = "Posted by " + p.clientName + " • Deadline: " + p.deadline;
      document.getElementById("modalProjectDesc").textContent = p.description;
      document.getElementById("modalProjectBudget").textContent = "$" + p.budget.toFixed(2);
      document.getElementById("modalProjectDeadline").textContent = p.deadline;
      document.getElementById("modalProjectHired").textContent = p.hiredFreelancerName ? p.hiredFreelancerName : "None yet";

      const skillsBox = document.getElementById("modalProjectSkills");
      skillsBox.innerHTML = (p.skillsRequired || []).map(s => `<span class="skill-tag">${s}</span>`).join("");

      // Bid Action for Freelancers
      const bidSection = document.getElementById("modalBidActionSection");
      if (this.currentUser && this.currentUser.role === "FREELANCER" && p.status === "OPEN") {
        bidSection.style.display = "block";
      } else {
        bidSection.style.display = "none";
      }

      // Proposals Section for Client or Admin
      const propSection = document.getElementById("modalProposalsSection");
      const isOwner = this.currentUser && this.currentUser.id === p.clientId;
      const isAdmin = this.currentUser && this.currentUser.role === "ADMIN";

      if (isOwner || isAdmin) {
        propSection.style.display = "block";
        await this.loadProjectProposals(p.id, isOwner);
      } else {
        propSection.style.display = "none";
      }

      // Milestones & Escrow
      const addMilestoneBtn = document.getElementById("btnAddMilestoneBtn");
      if (isOwner && (p.status === "OPEN" || p.status === "IN_PROGRESS")) {
        addMilestoneBtn.style.display = "inline-block";
      } else {
        addMilestoneBtn.style.display = "none";
      }
      await this.loadProjectMilestones(p.id, isOwner);

      // In-app messaging
      const isHiredDev = this.currentUser && this.currentUser.id === p.hiredFreelancerId;
      const chatSection = document.getElementById("modalChatSection");
      if ((isOwner || isHiredDev || isAdmin) && p.hiredFreelancerId) {
        chatSection.style.display = "block";
        await this.loadChatMessages(p.id);
      } else {
        chatSection.style.display = "none";
      }

      // Reviews
      await this.loadProjectReviews(p.id, isOwner, isHiredDev);

      // Status action button (Freelancer submit / Client complete)
      this.renderStatusActionButton(p, isOwner, isHiredDev);

      this.openModal("projectDetailsModal");
    } catch (err) {
      alert("Error loading project: " + err.message);
    }
  },

  async loadProjectProposals(projectId, isOwner) {
    const listEl = document.getElementById("modalProposalsList");
    try {
      const proposals = await this.api("/projects/" + projectId + "/proposals");
      if (proposals.length === 0) {
        listEl.innerHTML = `<p style="font-size: 0.85rem; color: var(--gray);">No proposals submitted yet.</p>`;
        return;
      }

      listEl.innerHTML = proposals.map(pr => `
        <div style="border: 1px solid var(--border); padding: 0.75rem; border-radius: 6px; margin-bottom: 0.5rem; background: #fafafa;">
          <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 0.25rem;">
            <strong>${pr.freelancerName} <span style="font-size: 0.8rem; color: #d97706;">★ ${pr.freelancerRating.toFixed(1)}</span></strong>
            <span style="font-weight: 700; color: var(--success);">$${pr.bidAmount.toFixed(2)} (${pr.deliveryDays} days)</span>
          </div>
          <p style="font-size: 0.85rem; color: var(--gray); margin-bottom: 0.5rem;">${pr.coverLetter}</p>
          <div style="display: flex; justify-content: space-between; align-items: center;">
            <span class="status-badge ${pr.status}">${pr.status}</span>
            ${(isOwner && pr.status === "PENDING" && this.currentProject.status === "OPEN") ? `
              <div style="display: flex; gap: 0.35rem;">
                <button class="btn btn-success btn-sm" onclick="app.acceptProposal(${pr.id})">Accept & Hire</button>
                <button class="btn btn-outline btn-sm" onclick="app.rejectProposal(${pr.id})">Reject</button>
              </div>
            ` : ""}
          </div>
        </div>
      `).join("");
    } catch (err) {
      listEl.innerHTML = `<p style="color: var(--danger); font-size: 0.85rem;">${err.message}</p>`;
    }
  },

  async loadProjectMilestones(projectId, isOwner) {
    const listEl = document.getElementById("modalMilestonesList");
    try {
      const milestones = await this.api("/projects/" + projectId + "/milestones");
      if (milestones.length === 0) {
        listEl.innerHTML = `<p style="font-size: 0.85rem; color: var(--gray);">No milestones configured.</p>`;
        return;
      }

      listEl.innerHTML = milestones.map(m => `
        <div style="display: flex; justify-content: space-between; align-items: center; border-bottom: 1px solid var(--border); padding: 0.5rem 0;">
          <div>
            <strong>${m.title}</strong>
            <div style="font-size: 0.8rem; color: var(--gray);">$${m.amount.toFixed(2)} • Status: <span class="status-badge ${m.status}">${m.status}</span></div>
          </div>
          <div>
            ${(isOwner && m.status === "PENDING") ? `
              <button class="btn btn-primary btn-sm" onclick="app.fundMilestone(${m.id})">Fund Escrow</button>
            ` : ""}
            ${(isOwner && m.status === "FUNDED") ? `
              <button class="btn btn-success btn-sm" onclick="app.releaseMilestone(${m.id})">Release Payment</button>
            ` : ""}
          </div>
        </div>
      `).join("");
    } catch (err) {
      listEl.innerHTML = `<p style="color: var(--danger);">${err.message}</p>`;
    }
  },

  async loadChatMessages(projectId) {
    const box = document.getElementById("chatMessagesBox");
    try {
      const msgs = await this.api("/projects/" + projectId + "/messages");
      if (msgs.length === 0) {
        box.innerHTML = `<p style="font-size: 0.85rem; color: var(--gray); text-align: center; margin: auto;">No messages yet. Send a greeting to start chatting!</p>`;
        return;
      }
      box.innerHTML = msgs.map(m => {
        const isMine = this.currentUser && this.currentUser.id === m.senderId;
        return `
          <div class="chat-bubble ${isMine ? "mine" : "other"}">
            <div class="chat-sender">${m.senderName}</div>
            <div>${m.content}</div>
          </div>
        `;
      }).join("");
      box.scrollTop = box.scrollHeight;
    } catch (err) {
      box.innerHTML = `<p style="color: var(--danger);">${err.message}</p>`;
    }
  },

  async sendChatMessage() {
    const input = document.getElementById("chatInputText");
    const content = input.value.trim();
    if (!content || !this.currentProject) return;

    try {
      await this.api("/projects/" + this.currentProject.id + "/messages", {
        method: "POST",
        body: JSON.stringify({ content })
      });
      input.value = "";
      this.loadChatMessages(this.currentProject.id);
    } catch (err) {
      alert("Error sending message: " + err.message);
    }
  },

  async loadProjectReviews(projectId, isOwner, isHiredDev) {
    const listEl = document.getElementById("modalReviewsList");
    const formEl = document.getElementById("modalSubmitReviewForm");
    try {
      const reviews = await this.api("/projects/" + projectId + "/reviews");
      if (reviews.length === 0) {
        listEl.innerHTML = `<p style="font-size: 0.85rem; color: var(--gray);">No reviews yet.</p>`;
      } else {
        listEl.innerHTML = reviews.map(r => `
          <div style="background: var(--gray-light); padding: 0.5rem 0.75rem; border-radius: 6px; margin-bottom: 0.5rem; font-size: 0.85rem;">
            <strong>${r.reviewerName}</strong> → ${r.revieweeName} <span style="color: #d97706;">★ ${r.rating}/5</span>
            <div>"${r.comment}"</div>
          </div>
        `).join("");
      }

      // Show review submission form if project is COMPLETED and user hasn't reviewed yet
      if (this.currentProject.status === "COMPLETED" && (isOwner || isHiredDev)) {
        const hasReviewed = reviews.some(r => r.reviewerId === this.currentUser.id);
        formEl.style.display = hasReviewed ? "none" : "block";
      } else {
        formEl.style.display = "none";
      }
    } catch (err) {
      listEl.innerHTML = `<p style="color: var(--danger);">${err.message}</p>`;
    }
  },

  async submitReview() {
    const rating = document.getElementById("reviewRatingSelect").value;
    const comment = document.getElementById("reviewCommentText").value.trim();
    try {
      await this.api("/projects/" + this.currentProject.id + "/reviews", {
        method: "POST",
        body: JSON.stringify({ rating, comment })
      });
      this.showToast("Review submitted successfully!");
      document.getElementById("reviewCommentText").value = "";
      this.openProjectDetails(this.currentProject.id);
      this.fetchCurrentUser();
    } catch (err) {
      alert("Review Error: " + err.message);
    }
  },

  renderStatusActionButton(p, isOwner, isHiredDev) {
    const box = document.getElementById("modalStatusActionSection");
    if (p.status === "IN_PROGRESS" && isHiredDev) {
      box.innerHTML = `<button class="btn btn-primary" onclick="app.updateProjectStatus('SUBMITTED')">Submit Deliverable for Approval</button>`;
      box.style.display = "flex";
    } else if (p.status === "SUBMITTED" && isOwner) {
      box.innerHTML = `<button class="btn btn-success" onclick="app.updateProjectStatus('COMPLETED')">Approve Work & Mark COMPLETED</button>`;
      box.style.display = "flex";
    } else {
      box.style.display = "none";
    }
  },

  async updateProjectStatus(status) {
    try {
      await this.api("/projects/" + this.currentProject.id + "/status", {
        method: "POST",
        body: JSON.stringify({ status })
      });
      this.showToast("Project status updated to " + status);
      this.openProjectDetails(this.currentProject.id);
      this.loadProjects();
    } catch (err) {
      alert("Status transition error: " + err.message);
    }
  },

  // --- Proposal Handling ---
  openSubmitBidForm() {
    this.closeModal("projectDetailsModal");
    this.openModal("submitBidModal");
  },

  async handleBidSubmit(e) {
    e.preventDefault();
    const bidAmount = document.getElementById("bidAmount").value;
    const deliveryDays = document.getElementById("bidDeliveryDays").value;
    const coverLetter = document.getElementById("bidCoverLetter").value;

    try {
      await this.api("/projects/" + this.currentProject.id + "/proposals", {
        method: "POST",
        body: JSON.stringify({ bidAmount, deliveryDays, coverLetter })
      });
      this.closeModal("submitBidModal");
      this.showToast("Proposal submitted to client!");
      this.loadProjects();
    } catch (err) {
      alert("Bid Submission Error: " + err.message);
    }
  },

  async acceptProposal(propId) {
    if (!confirm("Are you sure you want to hire this freelancer and start the project?")) return;
    try {
      await this.api("/proposals/" + propId + "/accept", { method: "POST" });
      this.showToast("Freelancer hired! Project is now In Progress.");
      this.openProjectDetails(this.currentProject.id);
      this.loadProjects();
    } catch (err) {
      alert("Hiring Error: " + err.message);
    }
  },

  async rejectProposal(propId) {
    try {
      await this.api("/proposals/" + propId + "/reject", { method: "POST" });
      this.showToast("Proposal rejected.");
      this.openProjectDetails(this.currentProject.id);
    } catch (err) {
      alert("Error: " + err.message);
    }
  },

  // --- Escrow Actions ---
  async promptAddMilestone() {
    const title = prompt("Milestone Title (e.g. Phase 1 - UI Prototype):");
    if (!title) return;
    const amountStr = prompt("Amount in USD ($):", "500");
    if (!amountStr) return;
    const amount = parseFloat(amountStr);

    try {
      await this.api("/projects/" + this.currentProject.id + "/milestones", {
        method: "POST",
        body: JSON.stringify({ title, amount })
      });
      this.showToast("Milestone created.");
      this.loadProjectMilestones(this.currentProject.id, true);
    } catch (err) {
      alert("Error creating milestone: " + err.message);
    }
  },

  async fundMilestone(id) {
    try {
      await this.api("/milestones/" + id + "/fund", { method: "POST" });
      this.showToast("Milestone amount locked in simulated Escrow!");
      this.loadProjectMilestones(this.currentProject.id, true);
      this.loadStats();
    } catch (err) {
      alert("Fund error: " + err.message);
    }
  },

  async releaseMilestone(id) {
    if (!confirm("Release simulated escrow funds to the freelancer?")) return;
    try {
      await this.api("/milestones/" + id + "/release", { method: "POST" });
      this.showToast("Payment released to freelancer!");
      this.loadProjectMilestones(this.currentProject.id, true);
      this.loadStats();
    } catch (err) {
      alert("Release error: " + err.message);
    }
  },

  // --- Create Project Form ---
  async handleCreateProject(e) {
    e.preventDefault();
    const title = document.getElementById("pTitle").value;
    const category = document.getElementById("pCategory").value;
    const skills = document.getElementById("pSkills").value;
    const budget = document.getElementById("pBudget").value;
    const deadline = document.getElementById("pDeadline").value;
    const description = document.getElementById("pDescription").value;

    try {
      await this.api("/projects", {
        method: "POST",
        body: JSON.stringify({ title, category, skills, budget, deadline, description })
      });
      this.closeModal("createProjectModal");
      this.showToast("Project posted successfully!");
      this.loadProjects();
      if (this.activeView === "dashboard") this.renderDashboard();
    } catch (err) {
      alert("Error creating project: " + err.message);
    }
  },

  // --- Dashboard Rendering ---
  async renderDashboard() {
    if (!this.currentUser) return;
    document.getElementById("dashboardSummaryText").textContent = this.currentUser.summary;

    if (this.currentUser.role === "CLIENT") {
      document.getElementById("clientDashboard").style.display = "block";
      document.getElementById("freelancerDashboard").style.display = "none";
      await this.loadClientDashboard();
    } else if (this.currentUser.role === "FREELANCER") {
      document.getElementById("clientDashboard").style.display = "none";
      document.getElementById("freelancerDashboard").style.display = "block";
      await this.loadFreelancerDashboard();
    } else {
      this.showView("admin");
    }
  },

  async loadClientDashboard() {
    const tbody = document.getElementById("clientProjectsTableBody");
    try {
      const list = await this.api("/my-projects");
      if (list.length === 0) {
        tbody.innerHTML = `<tr><td colspan="6" style="text-align: center; color: var(--gray);">No projects posted yet. Click '+ Post New Project' above!</td></tr>`;
        return;
      }
      tbody.innerHTML = list.map(p => `
        <tr>
          <td>#${p.id}</td>
          <td><strong>${p.title}</strong></td>
          <td>$${p.budget.toFixed(2)}</td>
          <td><span class="status-badge ${p.status}">${p.status}</span></td>
          <td>${p.hiredFreelancerName ? p.hiredFreelancerName : "—"}</td>
          <td>
            <button class="btn btn-outline btn-sm" onclick="app.openProjectDetails(${p.id})">Manage</button>
          </td>
        </tr>
      `).join("");
    } catch (err) {
      tbody.innerHTML = `<tr><td colspan="6" style="color: var(--danger);">${err.message}</td></tr>`;
    }
  },

  async loadFreelancerDashboard() {
    const propTbody = document.getElementById("freelancerProposalsTableBody");
    const jobTbody = document.getElementById("freelancerContractsTableBody");

    try {
      const proposals = await this.api("/my-proposals");
      propTbody.innerHTML = proposals.length === 0 
        ? `<tr><td colspan="5" style="text-align: center; color: var(--gray);">No proposals submitted yet. Browse projects to submit bids!</td></tr>`
        : proposals.map(pr => `
          <tr>
            <td><strong>${pr.projectTitle}</strong></td>
            <td>$${pr.bidAmount.toFixed(2)}</td>
            <td>${pr.deliveryDays} days</td>
            <td><span class="status-badge ${pr.status}">${pr.status}</span></td>
            <td>${pr.createdAt ? pr.createdAt.substring(0, 10) : ""}</td>
          </tr>
        `).join("");
    } catch (err) {
      propTbody.innerHTML = `<tr><td colspan="5" style="color: var(--danger);">${err.message}</td></tr>`;
    }

    try {
      const jobs = await this.api("/my-projects");
      jobTbody.innerHTML = jobs.length === 0 
        ? `<tr><td colspan="5" style="text-align: center; color: var(--gray);">No active contracts yet.</td></tr>`
        : jobs.map(j => `
          <tr>
            <td><strong>${j.title}</strong></td>
            <td>${j.clientName}</td>
            <td>$${j.budget.toFixed(2)}</td>
            <td><span class="status-badge ${j.status}">${j.status}</span></td>
            <td><button class="btn btn-outline btn-sm" onclick="app.openProjectDetails(${j.id})">Open Project</button></td>
          </tr>
        `).join("");
    } catch (err) {
      jobTbody.innerHTML = `<tr><td colspan="5" style="color: var(--danger);">${err.message}</td></tr>`;
    }
  },

  // --- Profile Modal ---
  openProfileModal() {
    if (!this.currentUser) return;
    document.getElementById("profFullName").value = this.currentUser.fullName || "";
    document.getElementById("profEmail").value = this.currentUser.email || "";
    document.getElementById("profBio").value = this.currentUser.bio || "";

    const flFields = document.getElementById("freelancerProfileFields");
    if (this.currentUser.role === "FREELANCER") {
      flFields.style.display = "block";
      document.getElementById("profSkills").value = (this.currentUser.skills || []).join(", ");
      document.getElementById("profHourlyRate").value = this.currentUser.hourlyRate || 0;
      document.getElementById("profPortfolio").value = this.currentUser.portfolioUrl || "";
    } else {
      flFields.style.display = "none";
    }

    this.openModal("profileModal");
  },

  async handleUpdateProfile(e) {
    e.preventDefault();
    const fullName = document.getElementById("profFullName").value;
    const email = document.getElementById("profEmail").value;
    const bio = document.getElementById("profBio").value;

    const body = { fullName, email, bio };
    if (this.currentUser.role === "FREELANCER") {
      body.skills = document.getElementById("profSkills").value;
      body.hourlyRate = document.getElementById("profHourlyRate").value;
      body.portfolioUrl = document.getElementById("profPortfolio").value;
    }

    try {
      const updated = await this.api("/users/profile", {
        method: "PUT",
        body: JSON.stringify(body)
      });
      this.currentUser = updated;
      this.closeModal("profileModal");
      this.showToast("Profile updated successfully!");
      await this.fetchCurrentUser();
      this.loadProjects();
    } catch (err) {
      alert("Profile Update Error: " + err.message);
    }
  },

  // --- SDG-8 Stats & Charts ---
  async loadStats() {
    try {
      const stats = await this.api("/stats");

      // Hero stats
      document.getElementById("heroTotalProjects").textContent = stats.totalProjects || 0;
      document.getElementById("heroTotalFreelancers").textContent = stats.freelancerCount || 0;
      document.getElementById("heroEscrowVolume").textContent = "$" + (stats.totalEscrowDisbursed || 0).toLocaleString();

      // Stats page
      document.getElementById("statsTotalBudget").textContent = "$" + (stats.totalBudgetVolume || 0).toLocaleString();
      document.getElementById("statsEscrowDisbursed").textContent = "$" + (stats.totalEscrowDisbursed || 0).toLocaleString();
      document.getElementById("statsCompletedJobs").textContent = stats.completedProjects || 0;
      document.getElementById("statsSdgScore").textContent = stats.sdg8ImpactScore || 0;

      // Status Chart
      const statusBox = document.getElementById("statusChartContainer");
      const totalP = stats.totalProjects || 1;
      const statuses = [
        { label: "OPEN", val: stats.openProjects || 0, color: "#15803d" },
        { label: "IN PROGRESS", val: stats.inProgressProjects || 0, color: "#1d4ed8" },
        { label: "COMPLETED", val: stats.completedProjects || 0, color: "#7e22ce" },
        { label: "CANCELLED", val: stats.cancelledProjects || 0, color: "#b91c1c" }
      ];

      statusBox.innerHTML = statuses.map(s => {
        const pct = Math.round((s.val / totalP) * 100);
        return `
          <div class="bar-row">
            <span class="bar-label">${s.label} (${s.val})</span>
            <div class="bar-track">
              <div class="bar-fill" style="width: ${pct}%; background: ${s.color};"></div>
            </div>
          </div>
        `;
      }).join("");

      // Skills Demand Chart
      const skillsBox = document.getElementById("skillsChartContainer");
      const topSkills = stats.topSkills || {};
      const skillEntries = Object.entries(topSkills).sort((a,b) => b[1] - a[1]).slice(0, 5);
      const maxCount = skillEntries.length > 0 ? skillEntries[0][1] : 1;

      skillsBox.innerHTML = skillEntries.map(([skill, count]) => {
        const pct = Math.round((count / maxCount) * 100);
        return `
          <div class="bar-row">
            <span class="bar-label">${skill} (${count})</span>
            <div class="bar-track">
              <div class="bar-fill" style="width: ${pct}%;"></div>
            </div>
          </div>
        `;
      }).join("");

    } catch (err) {
      console.error(err);
    }
  },

  // --- Admin Console ---
  async loadAdminData() {
    const tbody = document.getElementById("adminUsersTableBody");
    try {
      const users = await this.api("/users");
      tbody.innerHTML = users.map(u => `
        <tr>
          <td>#${u.id}</td>
          <td><strong>${u.username}</strong></td>
          <td>${u.fullName}</td>
          <td><span class="role-chip ${u.role}">${u.role}</span></td>
          <td>${u.email}</td>
          <td>${u.blocked 
            ? `<span class="status-badge CANCELLED">BLOCKED</span>` 
            : `<span class="status-badge OPEN">ACTIVE</span>`}</td>
          <td>
            ${u.id !== this.currentUser.id ? `
              ${u.blocked 
                ? `<button class="btn btn-outline btn-sm" onclick="app.unblockUser(${u.id})">Unblock</button>` 
                : `<button class="btn btn-danger btn-sm" onclick="app.blockUser(${u.id})">Block</button>`}
            ` : `<span style="font-size: 0.8rem; color: var(--gray);">You</span>`}
          </td>
        </tr>
      `).join("");
    } catch (err) {
      tbody.innerHTML = `<tr><td colspan="7" style="color: var(--danger);">${err.message}</td></tr>`;
    }
  },

  async blockUser(id) {
    if (!confirm("Are you sure you want to suspend this user?")) return;
    try {
      await this.api("/users/" + id + "/block", { method: "POST" });
      this.showToast("User suspended.");
      this.loadAdminData();
    } catch (err) {
      alert("Error: " + err.message);
    }
  },

  async unblockUser(id) {
    try {
      await this.api("/users/" + id + "/unblock", { method: "POST" });
      this.showToast("User account reinstated.");
      this.loadAdminData();
    } catch (err) {
      alert("Error: " + err.message);
    }
  },

  // --- Modal Utilities ---
  openModal(id) {
    document.getElementById(id).classList.add("active");
  },

  closeModal(id) {
    document.getElementById(id).classList.remove("active");
  }
};

// Initialize app when DOM is ready
document.addEventListener("DOMContentLoaded", () => {
  app.init();
});
