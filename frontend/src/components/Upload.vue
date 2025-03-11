<script setup lang="ts">
import { ref } from 'vue';
import { api } from '../http-api';

const target = ref<HTMLInputElement>();

function submitFile() {
  if (target.value !== null && target.value !== undefined && target.value.files !== null) {
    const file = target.value.files[0];
    if (file === undefined)
      return;
    let formData = new FormData();
    formData.append("file", file);
    api.createImage(formData).then(() => {
      if (target.value !== undefined)
        target.value.value = '';
    }).catch(e => {
      console.log(e.message);
    });
  }
}

function handleFileUpload(event: Event) {
  target.value = (event.target as HTMLInputElement);
}
</script>

<template>
  <div class="upload-container">
    <h3>Upload an image</h3>
    <div class="form-group">
      <input type="file" id="file" ref="file" @change="handleFileUpload" class="form-control" />
    </div>
    <div class="form-group">
      <button @click="submitFile" class="submit-button">Submit</button>
    </div>
  </div>
</template>

<style scoped>
@import url("https://fonts.googleapis.com/css2?family=Poppins:wght@100;200;300;400;500;600;700;800;900&display=swap");

* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
  font-family: "Poppins", sans-serif;
}

.upload-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px;
  background: #252432;
  border-radius: 10px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  color: #fff;
}

h3 {
  margin-bottom: 20px;
  font-size: 24px;
  font-weight: bold;
}

.form-group {
  margin-bottom: 20px;
  width: 100%;
}

.form-control {
  width: 100%;
  padding: 10px;
  border: 2px solid #fff;
  border-radius: 30px;
  background: #000;
  color: #fff;
  outline: none;
  font-size: 1em;
}

.submit-button {
  padding: 10px 20px;
  background: #45f3ff;
  border: none;
  border-radius: 30px;
  color: #111;
  font-weight: 500;
  cursor: pointer;
  transition: 0.5s;
}

.submit-button:hover {
  box-shadow: 0 0 10px #45f3ff, 0 0 60px #45f3ff;
}
</style>