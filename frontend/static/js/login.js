// Hiện hoặc ẩn mật khẩu
const togglePassword = document.getElementById("togglePassword");
const passwordInput = document.getElementById("password");

if (togglePassword && passwordInput) {
    togglePassword.addEventListener("click", function () {
        const isPassword = passwordInput.type === "password";

        passwordInput.type = isPassword ? "text" : "password";
        this.textContent = isPassword ? "🙈" : "👁";
        this.setAttribute(
            "aria-label",
            isPassword ? "Ẩn mật khẩu" : "Hiện mật khẩu"
        );
    });
}

// Kiểm tra dữ liệu trước khi gửi form
const loginForm = document.getElementById("loginForm");
const errorMessage = document.getElementById("errorMessage");

if (loginForm) {
    loginForm.addEventListener("submit", function (event) {
        const email = document.getElementById("email").value.trim();
        const password = passwordInput.value.trim();

        if (email === "" || password === "") {
            event.preventDefault();
            errorMessage.textContent = "Vui lòng nhập đầy đủ email và mật khẩu.";
            return;
        }

        errorMessage.textContent = "";
    });
}
