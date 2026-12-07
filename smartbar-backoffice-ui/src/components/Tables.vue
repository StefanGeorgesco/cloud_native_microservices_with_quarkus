<script setup>
import { inject, onMounted, ref } from "vue";
import axios from "axios";

const tables = ref([]);

onMounted(async () => {
  const keyclock = inject("keyclock");
  const token = keyclock.keycloak.token;
  await axios
    .get("/api/tables", {
      headers: {
        Authorization: `Bearer ${token}`,
      },
    })
    .then((response) => {
      response.data.forEach((element) => tables.value.push(element));
    })
    .catch((error) => {
      console.error(error);
    });
});
</script>

<template>
  <h1 class="title">Smartbar - Tables overview</h1>

  <table>
    <thead>
      <tr>
        <th>Name</th>
        <th>Seats</th>
      </tr>
    </thead>
    <tbody>
      <tr v-for="table in tables" :key="table.id">
        <td>{{ table.name }}</td>
        <td>{{ table.seatCount }}</td>
      </tr>
    </tbody>
  </table>
</template>

<style scoped>
.title {
  margin-bottom: 16px;
}
table {
  width: 100%;
  border-collapse: collapse;
}

th,
td {
  border: 1px solid #ddd;
  padding: 8px;
}

th {
  background-color: #f2f2f2;
  text-align: left;
}
</style>
