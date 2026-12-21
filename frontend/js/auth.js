(function () {
  "use strict";

  var config = window.CAMPUSSPHERE_CONFIG || {};
  var client = null;
  var currentSession = null;
  var currentProfile = null;
  var live = false;

  function configured() {
    return Boolean(config.supabaseUrl && config.supabaseAnonKey && config.apiBaseUrl
      && config.supabaseUrl.indexOf("YOUR_") === -1
      && config.apiBaseUrl.indexOf("YOUR_") === -1);
  }

  function getEmailRedirectUrl() {
    var configuredUrl = typeof config.authRedirectUrl === "string" ? config.authRedirectUrl.trim() : "";
    return configuredUrl || (window.location.origin + window.location.pathname);
  }

  function readAuthCallbackError() {
    var hashParams = new URLSearchParams(window.location.hash.replace(/^#/, ""));
    var queryParams = new URLSearchParams(window.location.search);
    var errorCode = hashParams.get("error_code") || queryParams.get("error_code");
    var errorText = hashParams.get("error_description") || queryParams.get("error_description")
      || hashParams.get("error") || queryParams.get("error");

    if (!errorCode && !errorText) return null;

    var message;
    if (errorCode === "otp_expired") {
      message = "This confirmation link has expired or was already used. If you can already sign in, use Sign in. Otherwise enter your email and choose Resend confirmation email to receive a fresh link.";
    } else {
      message = errorText
        ? "Email confirmation could not be completed: " + errorText.replace(/\\+/g, " ")
        : "Email confirmation could not be completed. Please sign in or request a fresh confirmation email.";
    }

    // Remove one-time error parameters so refreshing does not show the same error again.
    try {
      window.history.replaceState({}, document.title, window.location.pathname);
    } catch (ignore) { }
    return message;
  }

  async function apiRequest(path, options) {
    if (!client) throw new Error("Supabase authentication is not configured.");
    var sessionResult = await client.auth.getSession();
    var activeSession = sessionResult.data && sessionResult.data.session;
    if (!activeSession) throw new Error("Your session has expired. Please sign in again.");
    currentSession = activeSession;

    var requestOptions = options || {};
    var headers = Object.assign({}, requestOptions.headers || {}, {
      "Authorization": "Bearer " + activeSession.access_token,
      "Accept": "application/json"
    });
    if (requestOptions.body) headers["Content-Type"] = "application/json";
    var response = await fetch(config.apiBaseUrl.replace(/\/$/, "") + path, {
      method: requestOptions.method || "GET",
      headers: headers,
      body: requestOptions.body
    });
    if (!response.ok) {
      var detail = "Request failed (" + response.status + ").";
      try {
        var payload = await response.json();
        detail = payload.detail || payload.message || payload.error || detail;
      } catch (ignore) { }
      throw new Error(detail);
    }
    if (response.status === 204) return null;
    return response.json();
  }

  window.CampusSphereAuth = {
    isLive: function () { return live; },
    profile: function () { return currentProfile; },
    api: apiRequest,
    listNotes: function () { return apiRequest("/api/notes"); },
    createNote: function (note) {
      return apiRequest("/api/notes", { method: "POST", body: JSON.stringify(note) });
    },
    updateNote: function (id, note) {
      return apiRequest("/api/notes/" + encodeURIComponent(id), { method: "PUT", body: JSON.stringify(note) });
    },
    deleteNote: function (id) {
      return apiRequest("/api/notes/" + encodeURIComponent(id), { method: "DELETE" });
    },
    listTasks: function () { return apiRequest("/api/tasks"); },
    createTask: function (task) {
      return apiRequest("/api/tasks", { method: "POST", body: JSON.stringify(task) });
    },
    updateTask: function (id, task) {
      return apiRequest("/api/tasks/" + encodeURIComponent(id), { method: "PUT", body: JSON.stringify(task) });
    },
    deleteTask: function (id) {
      return apiRequest("/api/tasks/" + encodeURIComponent(id), { method: "DELETE" });
    },
    listPersonalCalendarEvents: function () {
      return apiRequest("/api/calendar/events");
    },
    createPersonalCalendarEvent: function (event) {
      return apiRequest("/api/calendar/events", { method: "POST", body: JSON.stringify(event) });
    },
    updatePersonalCalendarEvent: function (id, event) {
      return apiRequest("/api/calendar/events/" + encodeURIComponent(id), { method: "PUT", body: JSON.stringify(event) });
    },
    deletePersonalCalendarEvent: function (id) {
      return apiRequest("/api/calendar/events/" + encodeURIComponent(id), { method: "DELETE" });
    },
    listNotifications: function () { return apiRequest("/api/notifications"); },
    markNotificationRead: function (id) {
      return apiRequest("/api/notifications/" + encodeURIComponent(id) + "/read", { method: "PATCH" });
    },
    markAllNotificationsRead: function () {
      return apiRequest("/api/notifications/read-all", { method: "PATCH" });
    },
    listBatches: function () { return apiRequest("/api/batches"); },
    createBatch: function (batch) {
      return apiRequest("/api/batches", { method: "POST", body: JSON.stringify(batch) });
    },
    joinBatch: function (inviteCode) {
      return apiRequest("/api/batches/join", { method: "POST", body: JSON.stringify({ inviteCode: inviteCode }) });
    },
    listBatchMembers: function (batchId) {
      return apiRequest("/api/batches/" + encodeURIComponent(batchId) + "/members");
    },
    updateBatchMemberRole: function (batchId, userId, role) {
      return apiRequest("/api/batches/" + encodeURIComponent(batchId) + "/members/" + encodeURIComponent(userId) + "/role", {
        method: "PATCH", body: JSON.stringify({ role: role })
      });
    },
    listBatchAnnouncements: function (batchId) {
      return apiRequest("/api/batches/" + encodeURIComponent(batchId) + "/announcements");
    },
    createBatchAnnouncement: function (batchId, announcement) {
      return apiRequest("/api/batches/" + encodeURIComponent(batchId) + "/announcements", {
        method: "POST", body: JSON.stringify(announcement)
      });
    },
    updateBatchAnnouncement: function (batchId, announcementId, announcement) {
      return apiRequest("/api/batches/" + encodeURIComponent(batchId) + "/announcements/" + encodeURIComponent(announcementId), {
        method: "PATCH", body: JSON.stringify(announcement)
      });
    },
    cancelBatchAnnouncement: function (batchId, announcementId) {
      return apiRequest("/api/batches/" + encodeURIComponent(batchId) + "/announcements/" + encodeURIComponent(announcementId) + "/cancel", {
        method: "POST", body: JSON.stringify({})
      });
    },
    listBatchAuditLog: function (batchId, limit) {
      return apiRequest("/api/batches/" + encodeURIComponent(batchId) + "/audit-log?limit=" + encodeURIComponent(limit || 50));
    },
    updateProfile: function (profile) {
      return apiRequest("/api/auth/me", { method: "PATCH", body: JSON.stringify(profile) });
    },
    listAcademicUniversities: function () {
      return apiRequest("/api/academic/universities");
    },
    createAcademicUniversity: function (item) {
      return apiRequest("/api/academic/universities", { method: "POST", body: JSON.stringify(item) });
    },
    listAcademicDepartments: function (universityId) {
      var query = universityId ? "?universityId=" + encodeURIComponent(universityId) : "";
      return apiRequest("/api/academic/departments" + query);
    },
    createAcademicDepartment: function (item) {
      return apiRequest("/api/academic/departments", { method: "POST", body: JSON.stringify(item) });
    },
    listDepartmentAdministrators: function (departmentId) {
      return apiRequest("/api/academic/departments/" + encodeURIComponent(departmentId) + "/administrators");
    },
    assignDepartmentAdministrator: function (departmentId, userId) {
      return apiRequest("/api/academic/departments/" + encodeURIComponent(departmentId) + "/administrators", {
        method: "POST", body: JSON.stringify({ userId: userId })
      });
    },
    revokeDepartmentAdministrator: function (departmentId, userId) {
      return apiRequest("/api/academic/departments/" + encodeURIComponent(departmentId) + "/administrators/" + encodeURIComponent(userId), {
        method: "DELETE"
      });
    },
    listAcademicPrograms: function (departmentId) {
      return apiRequest("/api/academic/programs?departmentId=" + encodeURIComponent(departmentId));
    },
    createAcademicProgram: function (item) {
      return apiRequest("/api/academic/programs", { method: "POST", body: JSON.stringify(item) });
    },
    listAcademicTerms: function (departmentId) {
      return apiRequest("/api/academic/terms?departmentId=" + encodeURIComponent(departmentId));
    },
    createAcademicTerm: function (item) {
      return apiRequest("/api/academic/terms", { method: "POST", body: JSON.stringify(item) });
    },
    createOfficialBatchCommunity: function (termId, item) {
      return apiRequest("/api/academic/terms/" + encodeURIComponent(termId) + "/community", {
        method: "POST", body: JSON.stringify(item)
      });
    },
    listAcademicCourses: function (departmentId) {
      return apiRequest("/api/academic/courses?departmentId=" + encodeURIComponent(departmentId));
    },
    createAcademicCourse: function (item) {
      return apiRequest("/api/academic/courses", { method: "POST", body: JSON.stringify(item) });
    },
    listAcademicOfferings: function (termId) {
      return apiRequest("/api/academic/offerings?termId=" + encodeURIComponent(termId));
    },
    createAcademicOffering: function (item) {
      return apiRequest("/api/academic/offerings", { method: "POST", body: JSON.stringify(item) });
    },
    enrollAcademicCourse: function (offeringId, batchId) {
      return apiRequest("/api/academic/offerings/" + encodeURIComponent(offeringId) + "/enroll", {
        method: "POST", body: JSON.stringify({ batchId: batchId })
      });
    },
    dropAcademicCourse: function (offeringId) {
      return apiRequest("/api/academic/offerings/" + encodeURIComponent(offeringId) + "/enroll", {
        method: "DELETE"
      });
    },
    listMyAcademicEnrollments: function () {
      return apiRequest("/api/academic/enrollments/me");
    },
    listStudyGroups: function (batchId) {
      return apiRequest("/api/batches/" + encodeURIComponent(batchId) + "/study-groups");
    },
    createStudyGroup: function (batchId, group) {
      return apiRequest("/api/batches/" + encodeURIComponent(batchId) + "/study-groups", {
        method: "POST", body: JSON.stringify(group)
      });
    },
    joinStudyGroup: function (groupId, inviteCode) {
      return apiRequest("/api/study-groups/" + encodeURIComponent(groupId) + "/join", {
        method: "POST", body: JSON.stringify({ inviteCode: inviteCode || "" })
      });
    },
    joinStudyGroupByInviteCode: function (batchId, inviteCode) {
      return apiRequest("/api/batches/" + encodeURIComponent(batchId) + "/study-groups/join", {
        method: "POST", body: JSON.stringify({ inviteCode: inviteCode || "" })
      });
    },
    listStudyGroupMembers: function (groupId) {
      return apiRequest("/api/study-groups/" + encodeURIComponent(groupId) + "/members");
    },
    listStudyGroupPosts: function (groupId) {
      return apiRequest("/api/study-groups/" + encodeURIComponent(groupId) + "/posts");
    },
    createStudyGroupPost: function (groupId, content) {
      return apiRequest("/api/study-groups/" + encodeURIComponent(groupId) + "/posts", {
        method: "POST", body: JSON.stringify({ content: content })
      });
    },
    listStudyGroupComments: function (groupId, postId) {
      return apiRequest("/api/study-groups/" + encodeURIComponent(groupId) + "/posts/" + encodeURIComponent(postId) + "/comments");
    },
    createStudyGroupComment: function (groupId, postId, body) {
      return apiRequest("/api/study-groups/" + encodeURIComponent(groupId) + "/posts/" + encodeURIComponent(postId) + "/comments", {
        method: "POST", body: JSON.stringify({ body: body })
      });
    },
    listStudyGroupAttachments: function (groupId, postId) {
      return apiRequest("/api/study-groups/" + encodeURIComponent(groupId) + "/posts/" + encodeURIComponent(postId) + "/attachments");
    },
    createStudyGroupAttachment: function (groupId, postId, attachment) {
      return apiRequest("/api/study-groups/" + encodeURIComponent(groupId) + "/posts/" + encodeURIComponent(postId) + "/attachments", {
        method: "POST", body: JSON.stringify(attachment)
      });
    },
    deleteStudyGroupAttachment: function (groupId, attachmentId) {
      return apiRequest("/api/study-groups/" + encodeURIComponent(groupId) + "/attachments/" + encodeURIComponent(attachmentId), {
        method: "DELETE"
      });
    },
    uploadStudyGroupAttachmentObject: async function (path, file, contentType) {
      if (!client || !live) throw new Error("Sign in before uploading a study-group attachment.");
      var result = await client.storage.from("study-group-files").upload(path, file, {
        contentType: contentType, cacheControl: "3600", upsert: false
      });
      if (result.error) throw result.error;
      return result.data;
    },
    downloadStudyGroupAttachmentFile: async function (path) {
      if (!client || !live) throw new Error("Sign in before downloading a study-group attachment.");
      var result = await client.storage.from("study-group-files").download(path);
      if (result.error) throw result.error;
      return result.data;
    },
    removeStudyGroupAttachmentObject: async function (path) {
      if (!client || !live) throw new Error("Sign in before removing a study-group attachment.");
      var result = await client.storage.from("study-group-files").remove([path]);
      if (result.error) throw result.error;
      return result.data;
    },
    reportStudyGroupContent: function (groupId, postId, report) {
      return apiRequest("/api/study-groups/" + encodeURIComponent(groupId) + "/posts/" + encodeURIComponent(postId) + "/reports", {
        method: "POST", body: JSON.stringify(report)
      });
    },
    listStudyGroupReports: function (groupId) {
      return apiRequest("/api/study-groups/" + encodeURIComponent(groupId) + "/reports");
    },
    decideStudyGroupReport: function (groupId, reportId, decision) {
      return apiRequest("/api/study-groups/" + encodeURIComponent(groupId) + "/reports/" + encodeURIComponent(reportId), {
        method: "PATCH", body: JSON.stringify(decision)
      });
    },
    removeStudyGroupPost: function (groupId, postId) {
      return apiRequest("/api/study-groups/" + encodeURIComponent(groupId) + "/posts/" + encodeURIComponent(postId), {
        method: "DELETE"
      });
    },
    removeStudyGroupComment: function (groupId, postId, commentId) {
      return apiRequest("/api/study-groups/" + encodeURIComponent(groupId) + "/posts/" + encodeURIComponent(postId)
        + "/comments/" + encodeURIComponent(commentId), { method: "DELETE" });
    },
    leaveStudyGroup: function (groupId) {
      return apiRequest("/api/study-groups/" + encodeURIComponent(groupId) + "/leave", { method: "POST" });
    },
    deleteStudyGroup: function (groupId) {
      return apiRequest("/api/study-groups/" + encodeURIComponent(groupId), { method: "DELETE" });
    },
    listBatchCourses: function (batchId) {
      return apiRequest("/api/batches/" + encodeURIComponent(batchId) + "/courses");
    },
    createBatchCourse: function (batchId, course) {
      return apiRequest("/api/batches/" + encodeURIComponent(batchId) + "/courses", {
        method: "POST", body: JSON.stringify(course)
      });
    },
    listBatchMaterials: function (batchId) {
      return apiRequest("/api/batches/" + encodeURIComponent(batchId) + "/materials");
    },
    createBatchMaterial: function (batchId, material) {
      return apiRequest("/api/batches/" + encodeURIComponent(batchId) + "/materials", {
        method: "POST", body: JSON.stringify(material)
      });
    },
    saveBatchMaterial: function (batchId, materialId) {
      return apiRequest("/api/batches/" + encodeURIComponent(batchId) + "/materials/" + encodeURIComponent(materialId) + "/save", {
        method: "POST"
      });
    },
    getBatchMaterial: function (materialId) {
      return apiRequest("/api/materials/" + encodeURIComponent(materialId));
    },
    uploadBatchMaterialFile: async function (path, file, contentType) {
      if (!client || !live) throw new Error("Sign in before uploading a shared file.");
      var result = await client.storage.from("batch-materials").upload(path, file, {
        contentType: contentType,
        cacheControl: "3600",
        upsert: false
      });
      if (result.error) throw result.error;
      return result.data;
    },
    userId: function () { return currentSession && currentSession.user ? currentSession.user.id : null; },
    listPersonalFiles: function () { return apiRequest("/api/personal-files"); },
    getPersonalFileUsage: function () { return apiRequest("/api/personal-files/usage"); },
    createPersonalFile: function (file) {
      return apiRequest("/api/personal-files", { method: "POST", body: JSON.stringify(file) });
    },
    deletePersonalFile: function (id) {
      return apiRequest("/api/personal-files/" + encodeURIComponent(id), { method: "DELETE" });
    },
    uploadPersonalFileObject: async function (path, file, contentType) {
      if (!client || !live) throw new Error("Sign in before uploading a personal file.");
      var result = await client.storage.from("personal-files").upload(path, file, {
        contentType: contentType,
        cacheControl: "3600",
        upsert: false
      });
      if (result.error) throw result.error;
      return result.data;
    },
    downloadPersonalFileUrl: async function (path) {
      if (!client || !live) throw new Error("Sign in before downloading a personal file.");
      var result = await client.storage.from("personal-files").createSignedUrl(path, 60);
      if (result.error) throw result.error;
      return result.data.signedUrl;
    },
    removePersonalFileObject: async function (path) {
      if (!client || !live) throw new Error("Sign in before removing a personal file.");
      var result = await client.storage.from("personal-files").remove([path]);
      if (result.error) throw result.error;
      return result.data;
    },
    downloadBatchMaterialFile: async function (path) {
      if (!client || !live) throw new Error("Sign in before downloading a shared file.");
      var result = await client.storage.from("batch-materials").download(path);
      if (result.error) throw result.error;
      return result.data;
    },
    removeBatchMaterialFile: async function (path) {
      if (!client || !live) throw new Error("Sign in before cleaning up a shared file.");
      var result = await client.storage.from("batch-materials").remove([path]);
      if (result.error) throw result.error;
      return result.data;
    },
    signOut: async function () {
      if (client) await client.auth.signOut();
      window.location.reload();
    }
  };

  function renderGate(mode, message, success, showResend, prefillEmail) {
    var gate = document.getElementById("authGate");
    if (!gate) return;
    var isRegister = mode === "register";
    var html = '<div class="auth-card">'
      + '<div class="auth-brand"><span class="auth-brand-mark">✦</span><span>CampusSphere</span></div>'
      + '<div class="auth-eyebrow">YOUR UNIVERSITY WORKSPACE</div>'
      + '<h1>' + (isRegister ? "Create your student account" : "Welcome back") + '</h1>'
      + '<p class="auth-subtitle">' + (isRegister ? "Set up your academic workspace." : "Sign in to access your personal and shared academic workspace.") + '</p>'
      + (message ? '<div class="auth-message ' + (success ? "success" : "error") + '">' + escapeHtml(message) + '</div>' : "")
      + '<div class="auth-tabs"><button type="button" data-auth-mode="login" class="' + (!isRegister ? "active" : "") + '">Sign in</button><button type="button" data-auth-mode="register" class="' + (isRegister ? "active" : "") + '">Create account</button></div>'
      + '<form id="authForm" novalidate>'
      + (isRegister
        ? '<div class="auth-field"><label for="authFullName">Full name</label><input id="authFullName" name="fullName" autocomplete="name" required maxlength="100" placeholder="Your full name"></div>'
          + '<div class="auth-field"><label for="authStudentId">Student ID</label><input id="authStudentId" name="studentId" maxlength="60" placeholder="University student ID"></div>'
          + '<div class="auth-grid"><div class="auth-field"><label for="authDepartment">Department</label><input id="authDepartment" name="department" maxlength="120" placeholder="e.g. EEE"></div>'
          + '<div class="auth-field"><label for="authSemester">Semester</label><input id="authSemester" name="semester" maxlength="60" placeholder="e.g. 5th Semester"></div></div>'
        : "")
      + '<div class="auth-field"><label for="authEmail">University email</label><input id="authEmail" name="email" type="email" autocomplete="email" required placeholder="name@university.edu"' + (prefillEmail ? ' value="' + escapeHtml(prefillEmail) + '"' : '') + '></div>'
      + '<div class="auth-field"><label for="authPassword">Password</label><input id="authPassword" name="password" type="password" autocomplete="' + (isRegister ? "new-password" : "current-password") + '" required minlength="8" placeholder="At least 8 characters"></div>'
      + '<button class="auth-submit" type="submit">' + (isRegister ? "Create account" : "Sign in") + '</button>'
      + '</form>'
      + (showResend ? '<button class="auth-resend" type="button" data-resend-confirmation>Resend confirmation email</button>' : '')
      + '<p class="auth-footnote">Your account is secured by Supabase authentication. Your profile role is assigned by the platform, not by registration.</p>'
      + '<div class="auth-config-hint">CampusSphere live authentication is enabled. If sign-in cannot reach the API, check the project configuration and backend status.</div>'
      + '</div>';
    gate.innerHTML = html;
    gate.hidden = false;

    gate.querySelectorAll("[data-auth-mode]").forEach(function (button) {
      button.addEventListener("click", function () { renderGate(button.dataset.authMode); });
    });

    var resendButton = gate.querySelector("[data-resend-confirmation]");
    if (resendButton) {
      resendButton.addEventListener("click", async function () {
        var emailInput = document.getElementById("authEmail");
        var resendEmail = emailInput ? emailInput.value.trim() : "";
        if (!resendEmail) {
          renderGate("login", "Enter your email address first, then request another confirmation email.", false, true);
          return;
        }
        resendButton.disabled = true;
        resendButton.textContent = "Sending confirmation email…";
        try {
          var resendResult = await client.auth.resend({
            type: "signup",
            email: resendEmail,
            options: {
              emailRedirectTo: getEmailRedirectUrl()
            }
          });
          if (resendResult.error) throw resendResult.error;
          renderGate("login", "A new confirmation email has been requested. Check your inbox and spam folder.", true, false, resendEmail);
        } catch (error) {
          renderGate("login", error.message || "Could not resend the confirmation email. Please try again later.", false, true, resendEmail);
        }
      });
    }

    var form = document.getElementById("authForm");
    form.addEventListener("submit", async function (event) {
      event.preventDefault();
      var submit = form.querySelector(".auth-submit");
      submit.disabled = true;
      submit.textContent = isRegister ? "Creating account…" : "Signing in…";
      var email = document.getElementById("authEmail").value.trim();
      var password = document.getElementById("authPassword").value;
      try {
        if (isRegister) {
          var signup = await client.auth.signUp({
            email: email,
            password: password,
            options: {
              // Confirmation links must return to the deployed GitHub Pages app.
              emailRedirectTo: getEmailRedirectUrl(),
              data: {
                full_name: document.getElementById("authFullName").value.trim(),
                student_id: document.getElementById("authStudentId").value.trim(),
                department: document.getElementById("authDepartment").value.trim(),
                semester: document.getElementById("authSemester").value.trim()
              }
            }
          });
          if (signup.error) throw signup.error;
          if (!signup.data.session) {
            renderGate("login", "Account created. Check your email to verify the address, then sign in.", true);
            return;
          }
          await completeLogin(signup.data.session);
        } else {
          var signin = await client.auth.signInWithPassword({ email: email, password: password });
          if (signin.error) throw signin.error;
          await completeLogin(signin.data.session);
        }
      } catch (error) {
        var authMessage = error.message || "Authentication failed.";
        renderGate(mode, authMessage, false, /email not confirmed/i.test(authMessage), email);
      }
    });
  }

  function escapeHtml(value) {
    return String(value).replace(/[&<>"']/g, function (character) {
      return { "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[character];
    });
  }

  async function completeLogin(session) {
    currentSession = session;
    var profile = await apiRequest("/api/auth/me");
    currentProfile = profile;
    live = true;

    var gate = document.getElementById("authGate");
    if (gate) gate.hidden = true;
    var shell = document.querySelector(".app-shell");
    if (shell) shell.classList.remove("auth-locked");

    var roleSelect = document.getElementById("roleSelect");
    if (roleSelect) roleSelect.style.display = "none";

    var profileMenu = document.querySelector(".profile-menu");
    if (profileMenu && !document.getElementById("authLogout")) {
      var logout = document.createElement("button");
      logout.id = "authLogout";
      logout.type = "button";
      logout.className = "auth-logout";
      logout.textContent = "Sign out";
      logout.addEventListener("click", function () { window.CampusSphereAuth.signOut(); });
      profileMenu.appendChild(logout);
    }
    if (profile && profile.fullName) {
      var topName = document.getElementById("topName");
      if (topName) topName.textContent = profile.fullName;
      var topRole = document.getElementById("topRole");
      if (topRole) topRole.textContent = (profile.role || "STUDENT").replaceAll("_", " ");
      var avatar = document.getElementById("topAvatar");
      if (avatar) avatar.textContent = profile.fullName.split(/\s+/).map(function (part) { return part[0]; }).join("").slice(0, 2).toUpperCase();
    }
    window.dispatchEvent(new CustomEvent("campussphere:authenticated", { detail: { profile: profile } }));
  }

  async function initialize() {
    if (!configured()) {
      window.CampusSphereAuth.mode = "demo";
      return;
    }

    var gate = document.getElementById("authGate");
    var shell = document.querySelector(".app-shell");
    if (gate) gate.hidden = false;
    if (shell) shell.classList.add("auth-locked");

    if (!window.supabase || !window.supabase.createClient) {
      renderGate("login", "The authentication library could not be loaded. Check your internet connection and refresh.");
      return;
    }

    try {
      client = window.supabase.createClient(config.supabaseUrl, config.supabaseAnonKey, {
        auth: { persistSession: true, autoRefreshToken: true, detectSessionInUrl: true }
      });
    } catch (error) {
      renderGate("login", "CampusSphere could not initialize secure sign-in: " + error.message);
      return;
    }

    // Render the sign-in interface before waiting for local session restoration.
    // If browser storage or the Supabase auth lock stalls, users must never see
    // an empty full-screen gate with no explanation or way to sign in.
    renderGate("login");

    client.auth.onAuthStateChange(function (event, newSession) {
      currentSession = newSession;
      if (event === "SIGNED_OUT") {
        live = false;
        window.location.reload();
      }
    });

    var callbackError = readAuthCallbackError();
    var stored;
    var sessionTimeoutId;
    try {
      stored = await Promise.race([
        client.auth.getSession(),
        new Promise(function (resolve) {
          sessionTimeoutId = window.setTimeout(function () {
            resolve({ startupTimeout: true });
          }, 12000);
        })
      ]);
    } catch (error) {
      renderGate("login", "CampusSphere could not restore your saved session: " + error.message + ". You can sign in again below.");
      return;
    } finally {
      if (sessionTimeoutId) window.clearTimeout(sessionTimeoutId);
    }

    if (stored && stored.startupTimeout) {
      renderGate("login", "Checking your saved session took too long. You can sign in again below.");
      return;
    }
    if (stored.error) {
      renderGate("login", "CampusSphere could not restore your saved session: " + stored.error.message + ". You can sign in again below.");
      return;
    }
    if (stored.data && stored.data.session) {
      try {
        await completeLogin(stored.data.session);
      } catch (error) {
        renderGate("login", "Your Supabase session is valid, but the CampusSphere API could not complete sign-in: " + error.message);
      }
    } else if (callbackError) {
      renderGate("login", callbackError, false, true);
    } else {
      renderGate("login");
    }
  }

  document.addEventListener("DOMContentLoaded", initialize);
})();