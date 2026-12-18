<script setup>
import { ref, onMounted, computed } from 'vue'

const classePorNivel = {
  OPERACIONAL: 'verde',
  MANUTENCAO_NECESSARIA: 'amarela',
  CRITICO: 'vermelha',
}

const equipamentos = ref([])
const busca = ref('')

onMounted(async () => {
  const response = await fetch('http://localhost:8080/equipamentos')
  equipamentos.value = await response.json()
})

const filteredEquipamentos = computed(() => {
  return equipamentos.value.filter(equipamento =>
    equipamento.nome.toLowerCase().includes(busca.value.toLowerCase())
  )
})
</script>

<template>
  <h1>Equipamentos</h1>

  <input class="busca" v-model="busca" placeholder="Buscar equipamento..." />

  <div class="grade">
    <div
      v-for="equipamento in filteredEquipamentos"
      :key="equipamento.id"
      :class="['card', classePorNivel[equipamento.status]]"
    >
      <h3>{{ equipamento.nome }}</h3>
      <p>{{ equipamento.tipo }}</p>
      <p>{{ equipamento.dataInstalacao }}</p>
      <p class="status">{{ equipamento.status }}</p>
    </div>
  </div>
</template>

<style scoped>
.busca {
  display: block;
  width: 100%;
  max-width: 420px;
  margin: 0 auto 24px;
  padding: 10px 14px;
  font-size: 16px;
  border: 1px solid #ccc;
  border-radius: 8px;
  box-sizing: border-box;
}

.grade {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 16px;
  padding: 0 24px 24px;
}

.card {
  padding: 16px;
  border-radius: 10px;
  border-left: 6px solid transparent;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.15);
  text-align: left;
  color: #1a1a1a;
}

.card h3 { margin: 0 0 8px; color: #1a1a1a; }
.card p { margin: 4px 0; color: #333; }
.status { font-weight: 600; font-size: 14px; }

.verde { background: #d4f4dd; border-left-color: #1f9d4d; }
.amarela { background: #fff3c4; border-left-color: #d9a400; }
.vermelha { background: #ffd6d6; border-left-color: #d32f2f; }
</style>
