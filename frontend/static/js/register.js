// Hiện hoặc ẩn mật khẩu
const toggleButtons = document.querySelectorAll(".toggle-password");

toggleButtons.forEach(button => {
    button.addEventListener("click", function () {
        const input = document.getElementById(this.dataset.target);
        const isPassword = input.type === "password";

        input.type = isPassword ? "text" : "password";
        this.textContent = isPassword ? "🙈" : "👁";
    });
});

// Kiểm tra thông tin đăng ký
const registerForm = document.getElementById("registerForm");

if (registerForm) {
    registerForm.addEventListener("submit", function (event) {
        const fullName = document.getElementById("fullName").value.trim();
        const email = document.getElementById("email").value.trim();
        const password = document.getElementById("password").value;
        const confirmPassword = document.getElementById("confirmPassword").value;
        const errorMessage = document.getElementById("errorMessage");

        errorMessage.textContent = "";

        if (!fullName || !email || !password || !confirmPassword) {
            event.preventDefault();
            errorMessage.textContent = "Vui lòng nhập đầy đủ thông tin.";
            return;
        }

        if (password.length < 6) {
            event.preventDefault();
            errorMessage.textContent = "Mật khẩu phải có ít nhất 6 ký tự.";
            return;
        }

        if (password !== confirmPassword) {
            event.preventDefault();
            errorMessage.textContent = "Mật khẩu xác nhận không khớp.";
            return;
        }
    });
}
