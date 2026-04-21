const { createApp } = Vue;

createApp({
  data() {
    return {
      orders: [],
      loading: true,
      errorMessage: "",
    };
  },
  mounted() {
    this.loadOrders();
  },
  methods: {
    loadOrders() {
      axios
        .get("/api/orders/my-orders")
        .then((response) => {
          this.orders = response.data;
        })
        .catch((error) => {
          if (error.response && error.response.status === 401) {
            window.location.href = "/login";
            return;
          }
          this.errorMessage = "Không thể tải danh sách đơn hàng";
        })
        .finally(() => {
          this.loading = false;
        });
    },
    formatPrice(value) {
      return Number(value || 0).toFixed(2);
    },
    formatDate(value) {
      if (!value) {
        return "-";
      }
      return new Date(value).toLocaleString("vi-VN");
    },
    formatPrice(value) {
      return new Intl.NumberFormat("vi-VN", {
        style: "currency",
        currency: "VND",
      }).format(Number(value || 0) * 1000);
    },
    formatPriceVND(value) {
      return new Intl.NumberFormat("vi-VN", {
        style: "currency",
        currency: "VND",
      }).format(Number(value || 0) * 1000);
    },
    formatStatus(value) {
      const statusMap = {
        PENDING: "Chờ xử lý",
        CONFIRMED: "Đã xác nhận",
        SHIPPING: "Đang giao",
        DELIVERED: "Đã giao",
        CANCELLED: "Đã hủy",
      };
      return statusMap[value] || value;
    },
    formatPaymentMethod(value) {
      const paymentMap = {
        COD: "Thanh toán khi nhận hàng",
        QR: "Thanh toán bằng QR",
      };
      return paymentMap[value] || "-";
    },
  },
}).mount("#ordersApp");
