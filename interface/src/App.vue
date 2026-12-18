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

const hoje = new Date().toLocaleDateString('sv-SE')

onMounted(async () => {
  const response = await fetch('http://localhost:8080/equipamentos')
  equipamentos.value = await response.json()
})

const editandoId = ref(null)

function iniciarEdicao(equipamento) {
  novoEquipamento.value = {
    nome: equipamento.nome,
    tipo: equipamento.tipo,
    dataInstalacao: equipamento.dataInstalacao,
    status: equipamento.status,
  }
  editandoId.value = equipamento.id
  erro.value = ''
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

function cancelarEdicao() {
  novoEquipamento.value = formularioVazio()
  editandoId.value = null
  erro.value = ''
}

async function enviarFormulario() {
  erro.value = ''
  const editando = editandoId.value !== null
  const url = editando
    ? `http://localhost:8080/equipamentos/${editandoId.value}`
    : 'http://localhost:8080/equipamentos'

  const response = await fetch(url, {
    method: editando ? 'PUT' : 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(novoEquipamento.value),
  })

  if (!response.ok) {
    if (response.status === 400) {
      erro.value = 'Dados inválidos. Confira o nome, o tipo e a data (não pode ser no futuro).'
    } else if (response.status === 404) {
      erro.value = 'Esse equipamento não existe mais. Recarregue a página.'
    } else {
      erro.value = 'Não foi possível salvar o equipamento.'
    }
    return
  }

  const salvo = await response.json()
  equipamentos.value = editando
    ? equipamentos.value.map(equipamento => (equipamento.id === salvo.id ? salvo : equipamento))
    : [...equipamentos.value, salvo]

  cancelarEdicao()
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

  <form class="formulario" @submit.prevent="enviarFormulario">
    <h2>{{ editandoId ? 'Editar equipamento' : 'Cadastrar equipamento' }}</h2>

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

    <button type="submit">{{ editandoId ? 'Salvar' : 'Cadastrar' }}</button>
    <button v-if="editandoId" type="button" class="cancelar" @click="cancelarEdicao">Cancelar</button>
    <p v-if="erro" class="erro">{{ erro }}</p>
  </form>

  <input class="busca" v-model="busca" placeholder="Buscar equipamento..." />

  <div class="grade">
    <EquipamentoCard
      v-for="equipamento in equipamentosFiltrados"
      :key="equipamento.id"
      :equipamento="equipamento"
      @alterar-status="alterarStatus"
      @editar="iniciarEdicao"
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

.formulario .cancelar { background: #6b6b6b; }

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
