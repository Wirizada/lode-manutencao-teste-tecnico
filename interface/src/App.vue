<script setup>
import { ref, onMounted, computed } from 'vue'
import EquipamentoCard from './components/EquipamentoCard.vue'
import { rotuloPorStatus } from './status.js'

const equipamentos = ref([])
const busca = ref('')
const erro = ref('')

const novoEquipamento = ref(formularioVazio())

function formularioVazio() {
  return { nome: '', tipo: '', dataInstalacao: '', status: 'OPERACIONAL' }
}

const hoje = new Date().toLocaleDateString('pt-BR', {timeZone: 'America/Sao_Paulo'})

onMounted(async () => {
  const response = await fetch('http://localhost:8080/equipamentos')
  equipamentos.value = await response.json()
})

async function cadastrarEquipamento() {
  erro.value = ''
  const response = await fetch('http://localhost:8080/equipamentos', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(novoEquipamento.value),
  })

  if (!response.ok) {
    erro.value = response.status === 400
      ? 'Dados inválidos. Confira o nome, o tipo e a data (não pode ser no futuro).'
      : 'Não foi possível cadastrar o equipamento.'
    return
  }

  const criado = await response.json()
  equipamentos.value = [...equipamentos.value, criado]
  novoEquipamento.value = formularioVazio()
}

async function alterarStatus(id, novoStatus) {
  const response = await fetch(`http://localhost:8080/equipamentos/${id}/status`, {
    method: 'PATCH',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ status: novoStatus }),
  })
  if (!response.ok) return
  
  const atualizado = await response.json()
  equipamentos.value = equipamentos.value.map(equipamento =>
    equipamento.id === atualizado.id ? atualizado : equipamento
  )
}

async function apagarEquipamento(id) {
  const response = await fetch(`http://localhost:8080/equipamentos/${id}`, { method: 'DELETE' })

  if (!response.ok && response.status !== 404) return

  equipamentos.value = equipamentos.value.filter(equipamento => equipamento.id !== id)
}

const equipamentosFiltrados = computed(() => {
  return equipamentos.value.filter(equipamento =>
    equipamento.nome.toLowerCase().includes(busca.value.toLowerCase())
  )
})
</script>

<template>
  <h1>Equipamentos</h1>

  <form class="formulario" @submit.prevent="cadastrarEquipamento">
    <h2>Cadastrar equipamento</h2>

    <label>
      Nome
      <input v-model="novoEquipamento.nome" required placeholder="Ex: Bomba 1" />
    </label>

    <label>
      Tipo
      <input v-model="novoEquipamento.tipo" required placeholder="Ex: Bomba" />
    </label>

    <label>
      Data de instalação
      <input v-model="novoEquipamento.dataInstalacao" type="date" required :max="hoje" />
    </label>

    <label>
      Status
      <select v-model="novoEquipamento.status">
        <option v-for="(rotulo, valor) in rotuloPorStatus" :key="valor" :value="valor">
          {{ rotulo }}
        </option>
      </select>
    </label>

    <button type="submit">Cadastrar</button>
    <p v-if="erro" class="erro">{{ erro }}</p>
  </form>

  <input class="busca" v-model="busca" placeholder="Buscar equipamento..." />

  <div class="grade">
    <EquipamentoCard
      v-for="equipamento in equipamentosFiltrados"
      :key="equipamento.id"
      :equipamento="equipamento"
      @alterar-status="alterarStatus"
      @apagar="apagarEquipamento"
    />
  </div>
</template>

<style scoped>
.formulario {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 12px 16px;
  align-items: end;
  margin: 0 24px 24px;
  padding: 16px;
  border: 1px solid #ccc;
  border-radius: 10px;
  text-align: left;
}

.formulario h2 { grid-column: 1 / -1; margin: 0; font-size: 20px; }

.formulario label { display: flex; flex-direction: column; gap: 4px; font-size: 14px; }

.formulario input,
.formulario select {
  padding: 8px 10px;
  font-size: 15px;
  border: 1px solid #aaa;
  border-radius: 6px;
  box-sizing: border-box;
}

.formulario button {
  padding: 9px 14px;
  font-size: 15px;
  font-weight: 600;
  border: none;
  border-radius: 6px;
  background: #1f6feb;
  color: #fff;
  cursor: pointer;
}

.erro { grid-column: 1 / -1; margin: 0; color: #d32f2f; font-size: 14px; }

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
