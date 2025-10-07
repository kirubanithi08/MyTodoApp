const tableBody = document.querySelector("#todo-table tbody");
const prevBtn = document.getElementById("prev-btn");
const nextBtn = document.getElementById("next-btn");
const pageInfo = document.getElementById("page-info");

const addBtn = document.getElementById("add-btn");
const newTitleInput = document.getElementById("new-title");
const findBtn = document.getElementById("find-btn");
const findIdInput = document.getElementById("find-id");

let currentPage = 0;
const pageSize = 10;
let totalPages = 0;

const API_URL = "http://localhost:8080/api/mytodo"; // adjust if needed

// Fetch paginated todos
async function fetchTodos(page = 0) {
    try {
        const response = await fetch(`${API_URL}?page=${page}&size=${pageSize}`);
        const data = await response.json();

        totalPages = data.totalPages;
        currentPage = data.number;

        renderTable(data.content);
        updatePagination();
    } catch (error) {
        console.error("Error fetching todos:", error);
    }
}

// Render table rows
function renderTable(todos) {
    tableBody.innerHTML = "";
    todos.forEach(todo => {
        const row = document.createElement("tr");
        row.innerHTML = `
            <td>${todo.id}</td>
            <td><input type="text" value="${todo.title}" data-id="${todo.id}" class="edit-title"></td>
            <td><input type="checkbox" ${todo.isCompleted ? "checked" : ""} data-id="${todo.id}" class="edit-completed"></td>
            <td>
                <button class="update-btn" data-id="${todo.id}">Update</button>
                <button class="delete-btn" data-id="${todo.id}">Delete</button>
            </td>
        `;
        tableBody.appendChild(row);
    });

    // Add event listeners for update/delete
    document.querySelectorAll(".update-btn").forEach(btn => {
        btn.addEventListener("click", updateTodo);
    });
    document.querySelectorAll(".delete-btn").forEach(btn => {
        btn.addEventListener("click", deleteTodo);
    });
}

// Update Todo
async function updateTodo(e) {
    const id = e.target.dataset.id;
    const title = document.querySelector(`.edit-title[data-id='${id}']`).value;
    const isCompleted = document.querySelector(`.edit-completed[data-id='${id}']`).checked;

    try {
        const response = await fetch(`${API_URL}/${id}`, {
            method: "PUT",
            headers: {"Content-Type": "application/json"},
            body: JSON.stringify({title, isCompleted})
        });
        if (response.ok) {
            alert("Todo updated!");
            fetchTodos(currentPage);
        }
    } catch (error) {
        console.error("Error updating todo:", error);
    }
}

// Delete Todo
async function deleteTodo(e) {
    const id = e.target.dataset.id;
    if (!confirm(`Delete Todo ID ${id}?`)) return;

    try {
        const response = await fetch(`${API_URL}/${id}`, {method: "DELETE"});
        if (response.ok) {
            alert("Todo deleted!");
            fetchTodos(currentPage);
        }
    } catch (error) {
        console.error("Error deleting todo:", error);
    }
}

// Add new Todo
addBtn.addEventListener("click", async () => {
    const title = newTitleInput.value.trim();
    if (!title) return alert("Title cannot be empty!");

    try {
        const response = await fetch(API_URL, {
            method: "POST",
            headers: {"Content-Type": "application/json"},
            body: JSON.stringify({title, isCompleted: false})
        });
        if (response.ok) {
            newTitleInput.value = "";
            alert("Todo added!");
            fetchTodos(currentPage);
        }
    } catch (error) {
        console.error("Error adding todo:", error);
    }
});

// Find Todo by ID
findBtn.addEventListener("click", async () => {
    const id = findIdInput.value.trim();
    if (!id) return alert("Enter ID!");

    try {
        const response = await fetch(`${API_URL}/${id}`);
        if (response.ok) {
            const todo = await response.json();
            renderTable([todo]);
            totalPages = 1;
            currentPage = 0;
            updatePagination();
        } else {
            alert("Todo not found");
        }
    } catch (error) {
        console.error("Error finding todo:", error);
    }
});

// Pagination controls
prevBtn.addEventListener("click", () => {
    if (currentPage > 0) fetchTodos(currentPage - 1);
});
nextBtn.addEventListener("click", () => {
    if (currentPage + 1 < totalPages) fetchTodos(currentPage + 1);
});

function updatePagination() {
    pageInfo.textContent = `Page ${currentPage + 1} of ${totalPages}`;
    prevBtn.disabled = currentPage === 0;
    nextBtn.disabled = currentPage + 1 >= totalPages;
}

// Load first page automatically
fetchTodos(0);
