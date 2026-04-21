const { createApp } = Vue;

createApp({
  data() {
    return {
      cart: [],
      customerName: "",
      customerPhone: "",
      customerEmail: "",
      shippingAddress: "",
      paymentMethod: "COD",
      notes: "",
      loading: false,
      message: "",
      errorMessage: "",
      showQRCode: false,
    };
  },
  computed: {
    total() {
      return this.cart.reduce((sum, item) => {
        const finalPrice = item.price * (1 - (item.discountPercent || 0) / 100);
        return sum + finalPrice * item.quantity;
      }, 0);
    },
  },
  mounted() {
    this.loadCart();
  },
  methods: {
    loadCart() {
      this.cart = JSON.parse(localStorage.getItem("cart") || "[]");
    },
    saveCart() {
      localStorage.setItem("cart", JSON.stringify(this.cart));
    },
    formatPrice(value) {
      return Number(value || 0).toFixed(2);
    },
    formatPriceVND(value) {
      return new Intl.NumberFormat("vi-VN", {
        style: "currency",
        currency: "VND",
      }).format(Number(value || 0) * 1000);
    },
    changeQuantity(item, delta) {
      item.quantity += delta;
      if (item.quantity <= 0) {
        this.removeItem(item.id);
        return;
      }
      this.saveCart();
    },
    removeItem(itemId) {
      const index = this.cart.findIndex((item) => item.id === itemId);
      if (index > -1) {
        this.cart.splice(index, 1);
        this.saveCart();
      }
    },
    clearCart() {
      this.cart = [];
      this.saveCart();
    },
    checkout() {
      this.errorMessage = "";
      this.message = "";

      if (this.cart.length === 0) {
        this.errorMessage = "Giỏ hàng đang trống";
        return;
      }

      if (!this.shippingAddress.trim()) {
        this.errorMessage = "Vui lòng nhập địa chỉ giao hàng";
        return;
      }

      if (!this.customerName.trim()) {
        this.errorMessage = "Vui lòng nhập tên người nhận";
        return;
      }

      if (!this.customerPhone.trim()) {
        this.errorMessage = "Vui lòng nhập số điện thoại";
        return;
      }

      if (!this.customerEmail.trim()) {
        this.errorMessage = "Vui lòng nhập email";
        return;
      }

      if (!/.+@.+\..+/.test(this.customerEmail.trim())) {
        this.errorMessage = "Email không hợp lệ";
        return;
      }

      // Show QR code if payment method is QR
      if (this.paymentMethod === "QR") {
        this.showQRCode = true;
        return; // Stop here to let user see QR code
      }

      // Otherwise proceed with checkout
      this.processCheckout();
    },
    processCheckout() {
      this.errorMessage = "";
      this.message = "";

      try {
        // Reload cart from localStorage to ensure fresh data
        this.loadCart();
        console.log("Cart loaded:", this.cart);

        if (!this.cart || this.cart.length === 0) {
          this.errorMessage = "Giỏ hàng đang trống. Vui lòng thêm sản phẩm!";
          this.showQRCode = false;
          return;
        }

        // Validate cart items
        const items = this.cart.map((item) => {
          console.log("Processing item:", item);
          const phoneId =
            item.phoneId || item.id ? parseInt(item.phoneId || item.id) : null;
          const quantity = item.quantity ? parseInt(item.quantity) : null;

          console.log(
            `Item: ${item.name}, phoneId: ${phoneId}, quantity: ${quantity}`,
          );

          if (!phoneId || !quantity || quantity <= 0) {
            throw new Error(
              `Sản phẩm không hợp lệ: ${item.name} (ID: ${phoneId}, QT: ${quantity}). Vui lòng xóa giỏ hàng và thêm lại sản phẩm.`,
            );
          }

          return {
            phoneId: phoneId,
            quantity: quantity,
          };
        });

        const payload = {
          customerName: this.customerName.trim(),
          customerPhone: this.customerPhone.trim(),
          customerEmail: this.customerEmail.trim(),
          shippingAddress: this.shippingAddress.trim(),
          paymentMethod: this.paymentMethod.toUpperCase(),
          notes: this.notes.trim() || "",
          items: items,
        };

        console.log("Sending payload:", payload);

        this.loading = true;

        axios
          .post("/api/orders/checkout", payload)
          .then(() => {
            this.message = "Đặt hàng thành công";
            this.clearCart();
            this.showQRCode = false;
            setTimeout(() => {
              window.location.href = "/orders";
            }, 800);
          })
          .catch((error) => {
            console.error("Checkout error:", error);
            if (error.response && error.response.status === 401) {
              window.location.href = "/login";
              return;
            }
            if (error.response && error.response.data) {
              this.errorMessage = error.response.data;
            } else {
              this.errorMessage = "Thanh toán thất bại: " + error.message;
            }
            this.showQRCode = false;
          })
          .finally(() => {
            this.loading = false;
          });
      } catch (e) {
        console.error("Exception:", e);
        this.errorMessage = "Lỗi: " + e.message;
        this.loading = false;
        this.showQRCode = false;
      }
    },
    confirmQRPayment() {
      this.showQRCode = false;
      this.processCheckout();
    },
    cancelQRPayment() {
      this.showQRCode = false;
    },
  },
}).mount("#cartApp");
