const STORAGE_KEY = "codsoft-students";

const form = document.getElementById("studentForm");
const submitButton = document.getElementById("submitButton");
const resetButton = document.getElementById("resetButton");
const searchInput = document.getElementById("searchInput");
const clearSearchButton = document.getElementById("clearSearchButton");
const tableBody = document.getElementById("studentTableBody");
const emptyState = document.getElementById("emptyState");
const studentCount = document.getElementById("studentCount");

const fields = {
    editingRollNumber: document.getElementById("editingRollNumber"),
    name: document.getElementById("name"),
    rollNumber: document.getElementById("rollNumber"),
    grade: document.getElementById("grade"),
    course: document.getElementById("course"),
    email: document.getElementById("email"),
    phone: document.getElementById("phone")
};

let students = loadStudents();

form.addEventListener("submit", handleSubmit);
resetButton.addEventListener("click", resetForm);
searchInput.addEventListener("input", renderStudents);
clearSearchButton.addEventListener("click", () => {
    searchInput.value = "";
    renderStudents();
});

renderStudents();

function handleSubmit(event) {
    event.preventDefault();
    clearErrors();

    const student = {
        name: fields.name.value.trim(),
        rollNumber: fields.rollNumber.value.trim(),
        grade: fields.grade.value.trim(),
        course: fields.course.value.trim(),
        email: fields.email.value.trim(),
        phone: fields.phone.value.trim()
    };

    if (!validateStudent(student)) {
        return;
    }

    const editingRollNumber = fields.editingRollNumber.value;
    const duplicateRollNumber = students.some((existingStudent) => {
        return existingStudent.rollNumber.toLowerCase() === student.rollNumber.toLowerCase()
            && existingStudent.rollNumber.toLowerCase() !== editingRollNumber.toLowerCase();
    });

    if (duplicateRollNumber) {
        showError("rollNumber", "Roll number already exists.");
        return;
    }

    if (editingRollNumber) {
        students = students.map((existingStudent) => {
            return existingStudent.rollNumber === editingRollNumber ? student : existingStudent;
        });
    } else {
        students.push(student);
    }

    saveStudents();
    resetForm();
    renderStudents();
}

function validateStudent(student) {
    let isValid = true;

    if (!student.name) {
        showError("name", "Student name is required.");
        isValid = false;
    }

    if (!student.rollNumber) {
        showError("rollNumber", "Roll number is required.");
        isValid = false;
    } else if (!/^[A-Za-z0-9-]+$/.test(student.rollNumber)) {
        showError("rollNumber", "Use letters, numbers, or hyphens only.");
        isValid = false;
    }

    if (!student.grade) {
        showError("grade", "Grade is required.");
        isValid = false;
    }

    if (!student.course) {
        showError("course", "Course is required.");
        isValid = false;
    }

    if (!student.email) {
        showError("email", "Email is required.");
        isValid = false;
    } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(student.email)) {
        showError("email", "Enter a valid email address.");
        isValid = false;
    }

    if (!student.phone) {
        showError("phone", "Phone number is required.");
        isValid = false;
    } else if (!/^\d{10}$/.test(student.phone)) {
        showError("phone", "Enter a valid 10-digit phone number.");
        isValid = false;
    }

    return isValid;
}

function showError(fieldName, message) {
    document.getElementById(`${fieldName}Error`).textContent = message;
}

function clearErrors() {
    document.querySelectorAll(".error").forEach((errorElement) => {
        errorElement.textContent = "";
    });
}

function renderStudents() {
    const query = searchInput.value.trim().toLowerCase();
    const visibleStudents = students.filter((student) => {
        return [student.name, student.rollNumber, student.grade, student.course, student.email, student.phone]
            .join(" ")
            .toLowerCase()
            .includes(query);
    });

    tableBody.innerHTML = "";
    studentCount.textContent = `${students.length} ${students.length === 1 ? "student" : "students"}`;
    emptyState.style.display = visibleStudents.length ? "none" : "block";

    visibleStudents.forEach((student) => {
        const row = document.createElement("tr");
        row.innerHTML = `
            <td>${escapeHtml(student.name)}</td>
            <td>${escapeHtml(student.rollNumber)}</td>
            <td><span class="grade-pill">${escapeHtml(student.grade)}</span></td>
            <td>${escapeHtml(student.course)}</td>
            <td>${escapeHtml(student.email)}</td>
            <td>${escapeHtml(student.phone)}</td>
            <td class="actions">
                <div class="action-group">
                    <button type="button" data-action="edit" data-roll="${escapeHtml(student.rollNumber)}">Edit</button>
                    <button type="button" class="danger-button" data-action="delete" data-roll="${escapeHtml(student.rollNumber)}">Delete</button>
                </div>
            </td>
        `;
        tableBody.appendChild(row);
    });
}

tableBody.addEventListener("click", (event) => {
    const button = event.target.closest("button");
    if (!button) {
        return;
    }

    const rollNumber = button.dataset.roll;
    if (button.dataset.action === "edit") {
        editStudent(rollNumber);
    }

    if (button.dataset.action === "delete") {
        deleteStudent(rollNumber);
    }
});

function editStudent(rollNumber) {
    const student = students.find((item) => item.rollNumber === rollNumber);
    if (!student) {
        return;
    }

    fields.editingRollNumber.value = student.rollNumber;
    fields.name.value = student.name;
    fields.rollNumber.value = student.rollNumber;
    fields.grade.value = student.grade;
    fields.course.value = student.course;
    fields.email.value = student.email;
    fields.phone.value = student.phone;
    submitButton.textContent = "Update Student";
    fields.name.focus();
}

function deleteStudent(rollNumber) {
    const student = students.find((item) => item.rollNumber === rollNumber);
    if (!student || !confirm(`Remove ${student.name} from student records?`)) {
        return;
    }

    students = students.filter((item) => item.rollNumber !== rollNumber);
    saveStudents();

    if (fields.editingRollNumber.value === rollNumber) {
        resetForm();
    }

    renderStudents();
}

function resetForm() {
    form.reset();
    fields.editingRollNumber.value = "";
    submitButton.textContent = "Add Student";
    clearErrors();
}

function loadStudents() {
    const savedStudents = localStorage.getItem(STORAGE_KEY);
    if (!savedStudents) {
        return [];
    }

    try {
        return JSON.parse(savedStudents);
    } catch (error) {
        return [];
    }
}

function saveStudents() {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(students));
}

function escapeHtml(value) {
    return value
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;")
        .replaceAll("'", "&#039;");
}
