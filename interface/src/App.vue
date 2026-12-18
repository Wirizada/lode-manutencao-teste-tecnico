<script setup>
import { ref, onMounted, computed } from 'vue'
import EquipamentoCard from './components/EquipamentoCard.vue'

const equipamentos = ref([])
const busca = ref('')

onMounted(async () => {
  const response = await fetch('http://localhost:8080/equipamentos')
  equipamentos.value = await response.json()
})

const equipamentosFiltrados = computed(() => {
  return equipamentos.value.filter(equipamento =>
    equipamento.nome.toLowerCase().includes(busca.value.toLowerCase())
  )
})
</script>

<template>
  <h1>Equipamentos</h1>

  <input class="busca" v-model="busca" placeholder="Buscar equipamento..." />

  <div class="grade">
    <EquipamentoCard
      v-for="equipamento in equipamentosFiltrados"
      :key="equipamento.id"
      :equipamento="equipamento"
    />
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
</style>
