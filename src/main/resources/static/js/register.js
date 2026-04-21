const { createApp } = Vue;

createApp({
    data() {
        return {
            formData: {
                username: '',
                email: '',
                fullName: '',
                password: '',
                confirmPassword: ''
            },
            errorMessage: '',
            successMessage: '',
            loading: false
        }
    },
    methods: {
        registerUser() {
            this.errorMessage = '';
            this.successMessage = '';

            // Validation
            if (!this.formData.username || !this.formData.email || !this.formData.password) {
                this.errorMessage = 'Vui long nhap day du thong tin';
                return;
            }

            if (this.formData.password !== this.formData.confirmPassword) {
                this.errorMessage = 'Mat khau xac nhan khong khop';
                return;
            }

            if (this.formData.password.length < 6) {
                this.errorMessage = 'Mat khau phai co it nhat 6 ky tu';
                return;
            }

            this.loading = true;

            const userData = {
                username: this.formData.username,
                email: this.formData.email,
                fullName: this.formData.fullName,
                password: this.formData.password,
                role: 'USER'
            };

            axios.post('/api/users/register', userData)
                .then(response => {
                    this.successMessage = 'Dang ky thanh cong! Dang chuyen sang trang dang nhap...';
                    setTimeout(() => {
                        window.location.href = '/login';
                    }, 2000);
                })
                .catch(error => {
                    if (error.response && error.response.data) {
                        this.errorMessage = error.response.data;
                    } else {
                        this.errorMessage = 'Dang ky that bai. Vui long thu lai.';
                    }
                    this.loading = false;
                });
        }
    }
}).mount('#registerForm');
