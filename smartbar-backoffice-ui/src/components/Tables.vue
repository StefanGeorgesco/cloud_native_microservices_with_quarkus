<script setup>
import { onMounted, ref } from "vue";
import { OAuth2Client } from "@badgateway/oauth2-client";
import axios from "axios";

const tables = ref([]);

onMounted(async () => {
  const client = new OAuth2Client({
    server: "",
    clientId: "...",
  });

  console.log(client);

  await axios
    .get("/api/tables")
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
