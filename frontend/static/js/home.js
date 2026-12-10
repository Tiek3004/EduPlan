
// Lấy ngày hiện tại
function updateDate() {
    const today = new Date();

    const weekdays = [
        "Chủ Nhật", "Thứ Hai", "Thứ Ba", "Thứ Tư",
        "Thứ Năm", "Thứ Sáu", "Thứ Bảy"
    ];

    const months = [
        "Tháng 1", "Tháng 2", "Tháng 3", "Tháng 4",
        "Tháng 5", "Tháng 6", "Tháng 7", "Tháng 8",
        "Tháng 9", "Tháng 10", "Tháng 11", "Tháng 12"
    ];

    const currentDate = document.getElementById("currentDate");
    const currentMonth = document.getElementById("currentMonth");

    if (currentDate) {
        currentDate.textContent =
            weekdays[today.getDay()] + ", " + today.getDate();
    }

    if (currentMonth) {
        currentMonth.textContent =
            months[today.getMonth()] + ", " + today.getFullYear();
    }
}

updateDate();


// Lọc môn học
const tabs = document.querySelectorAll(".tab");

tabs.forEach(tab => {
    tab.addEventListener("click", function() {
        tabs.forEach(item => item.classList.remove("active"));
        this.classList.add("active");

        const subject = this.dataset.subject;
        console.log("Môn học được chọn:", subject);
    });
});


// Tìm kiếm nhiệm vụ
const searchInput = document.getElementById("searchInput");

if (searchInput) {
    searchInput.addEventListener("input", function() {
        const keyword = this.value.toLowerCase().trim();
        const tasks = document.querySelectorAll(".task-item");

        tasks.forEach(task => {
            const content = task.textContent.toLowerCase();

            task.style.display = content.includes(keyword)
                ? "block"
                : "none";
        });
    });
}


// Phím tắt Ctrl + K
document.addEventListener("keydown", function(event) {
    if ((event.ctrlKey || event.metaKey) &&
        event.key.toLowerCase() === "k") {

        event.preventDefault();

        if (searchInput) {
            searchInput.focus();
        }
    }
});


// Tạo kế hoạch mới
function createPlan() {
    window.location.href = "/schedule";
}


// Bắt đầu nhiệm vụ
function startTask(button) {
    const task = button.closest(".task-item");

    if (task) {
        const taskName = task.querySelector("h4");

        if (taskName) {
            alert("Bạn đang bắt đầu nhiệm vụ: " + taskName.textContent);
        }
    }
}


// Xem chi tiết nhiệm vụ
function showTaskDetail() {
    window.location.href = "/tasks";
}


// Thông báo
function showNotification() {
    alert("Bạn hiện có thông báo mới từ EduPlan!");
}


// Trợ lý AI
function openAI() {
    window.location.href = "/ai-assistant";
}


// Chọn tuần
const weekSelect = document.getElementById("weekSelect");

if (weekSelect) {
    weekSelect.addEventListener("change", function() {
        if (this.value === "last") {
            alert("Đang chọn dữ liệu tuần trước.");
        } else {
            alert("Đang chọn dữ liệu tuần này.");
        }
    });
}
