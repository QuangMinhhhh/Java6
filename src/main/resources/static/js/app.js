const { createApp } = Vue;

console.log("Vue loaded:", typeof Vue);
console.log("createApp:", typeof createApp);

try {
  const app = createApp({
    data() {
      return {
        phones: [],
        searchQuery: "",
        selectedBrand: "",
        cart: JSON.parse(localStorage.getItem("cart")) || [],
      };
    },
    computed: {
      brands() {
        return [
          ...new Set(this.phones.map((phone) => phone.brand).filter(Boolean)),
        ].sort();
      },
      filteredPhones() {
        return this.phones.filter((phone) => {
          const searchText = [
            phone.name,
            phone.brand,
            phone.model,
            phone.description,
            phone.storage,
            phone.ram,
          ]
            .filter(Boolean)
            .join(" ")
            .toLowerCase();
          const matchesSearch =
            !this.searchQuery.trim() ||
            searchText.includes(this.searchQuery.toLowerCase());
          const matchesBrand =
            !this.selectedBrand || phone.brand === this.selectedBrand;
          return matchesSearch && matchesBrand;
        });
      },
    },
    mounted() {
      console.log("Vue app mounted!");
      this.loadPhones();
    },
    methods: {
      loadPhones() {
        console.log("Loading phones...");
        axios
          .get("/api/products")
          .then((response) => {
            console.log("Phones loaded:", response.data.length);
            this.phones = response.data;
          })
          .catch((error) => {
            console.error("Lỗi khi tải danh sách sản phẩm:", error);
          });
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
      addToCart(phone) {
        if (phone.quantity <= 0) {
          alert("Sản phẩm hiện đang hết hàng!");
          return;
        }
        const existingItem = this.cart.find((item) => item.id === phone.id);
        if (existingItem) {
          existingItem.quantity++;
        } else {
          this.cart.push({
            id: phone.id,
            name: phone.name,
            price: phone.price,
            discountPercent: phone.discountPercent || 0,
            quantity: 1,
            imageUrl: phone.imageUrl,
          });
        }
        localStorage.setItem("cart", JSON.stringify(this.cart));
        alert('Đã thêm sản phẩm "' + phone.name + '" vào giỏ hàng!');
      },
    },
  });
  
  console.log("Mounting app to #app...");
  app.mount("#app");
  console.log("App mounted successfully!");
} catch (error) {
  console.error("Error creating Vue app:", error);
}
