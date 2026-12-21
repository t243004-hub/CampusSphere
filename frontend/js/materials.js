(function () {
  "use strict";

  var BUCKET = "batch-materials";
  var MAX_FILE_SIZE = 6 * 1024 * 1024;
  var CATEGORIES = [
    "Lecture Notes", "Lecture Slides", "Previous Questions", "Class Test Questions",
    "Lab Materials", "Lab Reports", "Assignments", "Project Resources",
    "Books & References", "Other Resources"
  ];
  var ALLOWED_MIME_TYPES = [
    "application/pdf", "application/msword",
    "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
    "application/vnd.ms-powerpoint",
    "application/vnd.openxmlformats-officedocument.presentationml.presentation",
    "application/vnd.ms-excel",
    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
    "image/png", "image/jpeg", "text/plain", "application/zip", "application/x-zip-compressed"
  ];
  var state = { batch: null, courses: [], materials: [], courseFilter: "all", search: "" };

  function escapeHtml(value) {
    return String(value == null ? "" : value).replace(/[&<>"']/g, function (c) {
      return { "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c];
    });
  }

  function toast(message) {
    var region = document.getElementById("toastRegion");
    if (!region) return;
    var item = document.createElement("div");
    item.className = "toast";
    item.textContent = message;
    region.appendChild(item);
    window.setTimeout(function () { item.remove(); }, 3200);
  }

  function isManager() {
    var role = String(state.batch && state.batch.membershipRole || "").toUpperCase();
    var profile = window.CampusSphereAuth && window.CampusSphereAuth.profile
      ? window.CampusSphereAuth.profile() : null;
    var globalRole = String(profile && profile.role || "").toUpperCase();
    return role === "CR" || role === "ACR" || role === "ADMIN"
      || globalRole === "PLATFORM_ADMIN" || globalRole === "DEPARTMENT_ADMIN";
  }

  function formatBytes(bytes) {
    if (bytes < 1024) return bytes + " B";
    if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(0) + " KB";
    return (bytes / (1024 * 1024)).toFixed(1) + " MB";
  }

  function formatDate(value) {
    if (!value) return "Recently";
    var date = new Date(value);
    return Number.isNaN(date.getTime()) ? "Recently" : date.toLocaleDateString();
  }

  function renderPanel() {
    if (!state.batch) return "";
    var canManage = isManager();
    var filtered = state.materials.filter(function (material) {
      var courseMatch = state.courseFilter === "all" || material.courseId === state.courseFilter;
      var text = (material.title + " " + material.courseCode + " " + material.category + " " + material.description).toLowerCase();
      return courseMatch && (!state.search || text.indexOf(state.search.toLowerCase()) !== -1);
    });

    var html = '<section id="liveBatchMaterialsPanel" class="panel" style="margin-top:15px">';
    html += '<div class="panel-head"><div><h3 class="panel-title">Course-wise shared materials</h3>';
    html += '<span class="small muted">Resources are visible only to active members of this batch.</span></div>';
    if (canManage) {
      html += '<div class="community-actions"><button class="btn btn-outline" data-material-action="add-course">＋ Add course</button>';
      html += '<button class="btn btn-primary" data-material-action="upload">↑ Upload material</button></div>';
    }
    html += '</div>';

    html += '<div class="library-filters" style="display:flex;gap:10px;flex-wrap:wrap;margin:14px 0">';
    html += '<input class="control" id="liveMaterialSearch" style="max-width:360px" type="search" placeholder="Search title, course or category..." value="' + escapeHtml(state.search) + '">';
    html += '<select class="control" id="liveMaterialCourseFilter" style="max-width:320px">';
    html += '<option value="all"' + (state.courseFilter === "all" ? " selected" : "") + '>All courses</option>';
    state.courses.forEach(function (course) {
      html += '<option value="' + escapeHtml(course.id) + '"' + (state.courseFilter === course.id ? " selected" : "") + '>';
      html += escapeHtml(course.courseCode + " · " + course.courseName) + '</option>';
    });
    html += '</select><span class="tag">' + filtered.length + ' resources</span></div>';

    if (!state.courses.length) {
      html += '<div class="empty-state" style="padding:24px 12px"><h3>No courses added yet</h3>';
      html += '<p class="muted small">' + (canManage
        ? "Add your batch courses first. Each course will have its own shared resource collection."
        : "Your CR or ACR can add the course list for this batch.") + '</p></div>';
    } else if (!filtered.length) {
      html += '<div class="empty-state" style="padding:24px 12px"><h3>No matching materials</h3>';
      html += '<p class="muted small">Try another search or course filter.</p></div>';
    } else {
      filtered.forEach(function (material) {
        html += '<div class="material-row"><div class="bullet-icon">▤</div><div class="row-main">';
        html += '<strong>' + escapeHtml(material.title) + '</strong>';
        html += '<span>' + escapeHtml(material.courseCode) + ' · ' + escapeHtml(material.category)
          + ' · ' + formatBytes(material.sizeBytes) + ' · ' + escapeHtml(material.uploadedByName || "Representative") + '</span>';
        if (material.description) html += '<span>' + escapeHtml(material.description) + '</span>';
        html += '<span class="small muted">Published ' + escapeHtml(formatDate(material.createdAt)) + '</span></div>';
        html += '<span class="tag">' + escapeHtml((material.fileName.split(".").pop() || "FILE").toUpperCase()) + '</span>';
        if (material.savedToMyNotes) {
          html += '<span class="tag green">✓ Saved</span>';
        } else {
          html += '<button class="btn btn-light" data-material-action="save" data-id="' + escapeHtml(material.id) + '">＋ Save to My Notes</button>';
        }
        html += '<button class="action-link" data-material-action="download" data-id="' + escapeHtml(material.id) + '">Download</button></div>';
      });
    }

    html += '<div class="notice-box" style="margin-top:12px">Saving a resource creates a private note under its matching course. The shared file remains in the batch library and is not duplicated into your personal storage.</div>';
    html += '</section>';
    return html;
  }

  function replacePanel() {
    var root = document.getElementById("liveBatchMaterialsPanel");
    if (root) root.outerHTML = renderPanel();
  }

  async function refresh(batch) {
    state.batch = batch || null;
    state.courses = [];
    state.materials = [];
    state.courseFilter = "all";
    state.search = "";
    if (!state.batch || !window.CampusSphereAuth || !window.CampusSphereAuth.isLive()) return;
    var results = await Promise.all([
      window.CampusSphereAuth.listBatchCourses(state.batch.id),
      window.CampusSphereAuth.listBatchMaterials(state.batch.id)
    ]);
    state.courses = Array.isArray(results[0]) ? results[0] : [];
    state.materials = Array.isArray(results[1]) ? results[1] : [];
  }

  function showModal(html) {
    var dialog = document.getElementById("modal");
    var content = document.getElementById("modalContent");
    if (!dialog || !content) return;
    content.innerHTML = '<div class="modal-inner">' + html + '</div>';
    dialog.showModal();
  }

  function showCourseModal() {
    if (!isManager()) return toast("Only the appointed CR, ACR or an administrator can add courses.");
    showModal(
      '<div class="modal-head"><h2>Add a batch course</h2><button class="close-btn" type="button" onclick="closeModal()">×</button></div>' +
      '<form id="batchCourseForm"><div class="form-grid">' +
      '<div class="field"><label for="batchCourseCode">Course code</label><input id="batchCourseCode" maxlength="40" required placeholder="e.g. ETE-3521"></div>' +
      '<div class="field"><label for="batchCourseName">Course name</label><input id="batchCourseName" maxlength="180" required placeholder="e.g. Digital Signal Processing"></div>' +
      '<div class="field full"><label for="batchCourseDescription">Description (optional)</label><textarea id="batchCourseDescription" maxlength="2000"></textarea></div>' +
      '</div><div class="form-actions"><button class="btn btn-outline" type="button" onclick="closeModal()">Cancel</button>' +
      '<button class="btn btn-primary" type="submit">Add course</button></div></form>'
    );
  }

  function showUploadModal() {
    if (!isManager()) return toast("Only the appointed CR, ACR or an administrator can upload shared materials.");
    if (!state.courses.length) return toast("Add at least one course before uploading a material.");
    var html = '<div class="modal-head"><h2>Publish course material</h2><button class="close-btn" type="button" onclick="closeModal()">×</button></div>';
    html += '<form id="batchMaterialForm"><div class="form-grid">';
    html += '<div class="field full"><label for="batchMaterialTitle">Material title</label><input id="batchMaterialTitle" maxlength="180" required placeholder="e.g. Linear Block Codes — Lecture Notes"></div>';
    html += '<div class="field"><label for="batchMaterialCourse">Course</label><select id="batchMaterialCourse" required>';
    state.courses.forEach(function (course) {
      html += '<option value="' + escapeHtml(course.id) + '">' + escapeHtml(course.courseCode + " · " + course.courseName) + '</option>';
    });
    html += '</select></div><div class="field"><label for="batchMaterialCategory">Category</label><select id="batchMaterialCategory">';
    CATEGORIES.forEach(function (category) { html += '<option>' + escapeHtml(category) + '</option>'; });
    html += '</select></div>';
    html += '<div class="field full"><label for="batchMaterialFile">Choose file</label><input id="batchMaterialFile" type="file" required accept=".pdf,.doc,.docx,.ppt,.pptx,.xls,.xlsx,.png,.jpg,.jpeg,.txt,.zip">';
    html += '<span class="hint">PDF, Word, PowerPoint, Excel, PNG/JPG, text or ZIP · maximum 6 MB per file.</span></div>';
    html += '<div class="field full"><label for="batchMaterialDescription">Description (optional)</label><textarea id="batchMaterialDescription" maxlength="2000" placeholder="Add a short explanation for students."></textarea></div>';
    html += '</div><div class="form-actions"><button class="btn btn-outline" type="button" onclick="closeModal()">Cancel</button>';
    html += '<button class="btn btn-primary" type="submit">Upload and publish</button></div></form>';
    showModal(html);
  }

  function detectMime(file) {
    var actual = String(file.type || "").toLowerCase();
    if (ALLOWED_MIME_TYPES.indexOf(actual) !== -1) return actual;
    var extension = (file.name.split(".").pop() || "").toLowerCase();
    var map = {
      pdf: "application/pdf", doc: "application/msword",
      docx: "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
      ppt: "application/vnd.ms-powerpoint",
      pptx: "application/vnd.openxmlformats-officedocument.presentationml.presentation",
      xls: "application/vnd.ms-excel",
      xlsx: "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
      png: "image/png", jpg: "image/jpeg", jpeg: "image/jpeg",
      txt: "text/plain", zip: "application/zip"
    };
    return map[extension] || "";
  }

  function safeFileName(fileName) {
    var name = String(fileName || "file").normalize("NFKD")
      .replace(/[^A-Za-z0-9 _.,'!&$@=;:+?()\-]/g, "_")
      .replace(/\s+/g, "_")
      .replace(/\.\.+/g, ".")
      .replace(/^\.+/, "");
    return (name || "file").slice(-150);
  }

  function newUuid() {
    if (window.crypto && window.crypto.randomUUID) return window.crypto.randomUUID();
    return "xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx".replace(/[xy]/g, function (c) {
      var random = Math.random() * 16 | 0;
      return (c === "x" ? random : (random & 3 | 8)).toString(16);
    });
  }

  async function submitCourse(event) {
    event.preventDefault();
    if (!isManager() || !state.batch) return toast("You are not authorized to add courses.");
    var button = event.target.querySelector('button[type="submit"]');
    button.disabled = true;
    button.textContent = "Adding course…";
    try {
      await window.CampusSphereAuth.createBatchCourse(state.batch.id, {
        courseCode: document.getElementById("batchCourseCode").value.trim(),
        courseName: document.getElementById("batchCourseName").value.trim(),
        description: document.getElementById("batchCourseDescription").value.trim()
      });
      window.closeModal();
      await refresh(state.batch);
      replacePanel();
      toast("Course added to " + state.batch.name + ".");
    } catch (error) {
      button.disabled = false;
      button.textContent = "Add course";
      toast(error.message || "Could not add the course.");
    }
  }

  async function submitMaterial(event) {
    event.preventDefault();
    if (!isManager() || !state.batch) return toast("You are not authorized to publish materials.");
    var fileInput = document.getElementById("batchMaterialFile");
    var file = fileInput && fileInput.files && fileInput.files[0];
    if (!file) return toast("Choose a file to upload.");
    if (file.size <= 0 || file.size > MAX_FILE_SIZE) return toast("The file must be smaller than or equal to 6 MB.");
    var mimeType = detectMime(file);
    if (!mimeType) return toast("This file type is not supported.");

    var courseId = document.getElementById("batchMaterialCourse").value;
    var course = state.courses.find(function (item) { return item.id === courseId; });
    if (!course) return toast("Select a valid course.");
    var title = document.getElementById("batchMaterialTitle").value.trim();
    if (!title) return toast("Enter a material title.");

    var button = event.target.querySelector('button[type="submit"]');
    button.disabled = true;
    button.textContent = "Uploading file…";
    var fileName = file.name;
    var storagePath = state.batch.id + "/" + courseId + "/" + newUuid() + "/" + safeFileName(fileName);
    var uploaded = false;

    try {
      await window.CampusSphereAuth.uploadBatchMaterialFile(storagePath, file, mimeType);
      uploaded = true;
      button.textContent = "Publishing material…";
      await window.CampusSphereAuth.createBatchMaterial(state.batch.id, {
        courseId: courseId,
        title: title,
        category: document.getElementById("batchMaterialCategory").value,
        description: document.getElementById("batchMaterialDescription").value.trim(),
        fileName: fileName.slice(-255),
        mimeType: mimeType,
        sizeBytes: file.size,
        storagePath: storagePath
      });
      window.closeModal();
      await refresh(state.batch);
      replacePanel();
      toast("Material published under " + course.courseCode + ".");
    } catch (error) {
      if (uploaded) {
        try { await window.CampusSphereAuth.removeBatchMaterialFile(storagePath); } catch (cleanupError) { /* Cleanup can be reviewed by a batch administrator. */ }
      }
      button.disabled = false;
      button.textContent = "Upload and publish";
      toast(error.message || "Could not publish the material.");
    }
  }

  async function saveMaterial(materialId) {
    var material = state.materials.find(function (item) { return item.id === materialId; });
    if (!material || !state.batch) return;
    if (material.savedToMyNotes) return toast("This material is already saved in My Notes.");
    try {
      var note = await window.CampusSphereAuth.saveBatchMaterial(state.batch.id, materialId);
      material.savedToMyNotes = true;
      replacePanel();
      window.dispatchEvent(new CustomEvent("campussphere:workspace-notes-updated", { detail: { note: note } }));
      toast(material.title + " saved under " + material.courseCode + " in My Notes.");
    } catch (error) {
      toast(error.message || "Could not save this material.");
    }
  }

  async function downloadMaterial(materialId) {
    try {
      var material = await window.CampusSphereAuth.getBatchMaterial(materialId);
      var blob = await window.CampusSphereAuth.downloadBatchMaterialFile(material.storagePath);
      var url = URL.createObjectURL(blob);
      var link = document.createElement("a");
      link.href = url;
      link.download = material.fileName || material.title || "campussphere-material";
      document.body.appendChild(link);
      link.click();
      link.remove();
      window.setTimeout(function () { URL.revokeObjectURL(url); }, 30000);
    } catch (error) {
      toast(error.message || "The shared file could not be downloaded.");
    }
  }

  document.addEventListener("click", function (event) {
    if (!(event.target instanceof Element)) return;
    var action = event.target.closest("[data-material-action]");
    if (!action) return;
    var type = action.dataset.materialAction;
    if (type === "add-course") showCourseModal();
    if (type === "upload") showUploadModal();
    if (type === "save") saveMaterial(action.dataset.id);
    if (type === "download") downloadMaterial(action.dataset.id);
  });

  document.addEventListener("submit", function (event) {
    if (event.target.id === "batchCourseForm") submitCourse(event);
    if (event.target.id === "batchMaterialForm") submitMaterial(event);
  });

  document.addEventListener("input", function (event) {
    if (event.target.id === "liveMaterialSearch") {
      state.search = event.target.value;
      replacePanel();
      var search = document.getElementById("liveMaterialSearch");
      if (search) {
        search.focus();
        search.setSelectionRange(state.search.length, state.search.length);
      }
    }
  });

  document.addEventListener("change", function (event) {
    if (event.target.id === "liveMaterialCourseFilter") {
      state.courseFilter = event.target.value;
      replacePanel();
    }
  });

  window.CampusSphereMaterials = {
    refresh: refresh,
    renderPanel: renderPanel,
    download: downloadMaterial
  };
})();
