<template>
  <div class="app">
    <h1>🧮 Java × Vue 計算機</h1>

    <div class="form">
      <input v-model="num1" type="number" placeholder="数値1" />
      <select v-model="op">
        <option value="+">+</option>
        <option value="-">-</option>
        <option value="*">*</option>
        <option value="/">/</option>
      </select>
      <input v-model="num2" type="number" placeholder="数値2" />
      <button @click="calculate">計算する</button>
    </div>

    <div v-if="result !== null" class="result">
      <h2>計算結果: {{ result }}</h2>
    </div>

    <div v-if="error" class="error">
      <p style="color: red;">エラー: {{ error }}</p>
    </div>
  </div>
</template>


<script setup>
import { ref } from 'vue'

const num1 = ref('')
const num2 = ref('')
const op = ref('+')
const result = ref(null)
const error = ref('')

const calculate = async () => {
  error.value = ''
  result.value = null

  // basic validation
  if (num1.value === '' || num2.value === '') {
    error.value = '両方の数値を入力してください。'
    return
  }

  const a = encodeURIComponent(num1.value)
  const b = encodeURIComponent(num2.value)
  const operation = encodeURIComponent(op.value)
  const url = `http://localhost:8080/calc?num1=${a}&num2=${b}&op=${operation}`

  try {
    const res = await fetch(url)
    if (!res.ok) {
      error.value = `サーバーエラー: ${res.status}`
      return
    }
    const data = await res.json()

    // backend is expected to return { result: number } or { error: string }
    if (data.result !== undefined) {
      result.value = data.result
    } else if (data.error) {
      error.value = data.error
    } else {
      error.value = '不明なレスポンスを受け取りました。'
    }
  } catch (e) {
    console.error(e)
    error.value = 'サーバーとの通信に失敗しました。'
  }
}
</script>

<style scoped>
.app {
  text-align: center;
  margin-top: 50px;
  font-family: "Segoe UI", sans-serif;
}

.form {
  margin-bottom: 20px;
}

input,
select,
button {
  margin: 5px;
  padding: 8px;
  font-size: 16px;
}

.result {
  font-size: 22px;
  font-weight: bold;
  margin-top: 20px;
}
</style>