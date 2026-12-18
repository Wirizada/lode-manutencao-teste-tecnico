<script setup>
import { computed } from 'vue'
import { rotuloPorStatus } from '../status.js'

const props = defineProps({
  equipamento: { type: Object, required: true },
})

const emit = defineEmits(['alterar-status', 'editar', 'apagar'])

function pedirParaApagar() {
  if (window.confirm(`Apagar o equipamento "${props.equipamento.nome}"?`)) {
    emit('apagar', props.equipamento.id)
  }
}

const classePorStatus = {
  OPERACIONAL: 'verde',
  MANUTENCAO_NECESSARIA: 'amarela',
  CRITICO: 'vermelha',
}

const dataFormatada = computed(() => {
  const [ano, mes, dia] = props.equipamento.dataInstalacao.split('-')
  return `${dia}/${mes}/${ano}`
})
</script>

<template>
  <div :class="['card', classePorStatus[equipamento.status]]">
    <h3>{{ equipamento.nome }}</h3>
    <p>{{ equipamento.tipo }}</p>
    <p>Instalado em {{ dataFormatada }}</p>
    <p class="status">{{ rotuloPorStatus[equipamento.status] }}</p>

    <label class="alterar">
      Alterar status
      <select :value="equipamento.status" @change="emit('alterar-status', equipamento.id, $event.target.value)">
        <option v-for="(rotulo, valor) in rotuloPorStatus" :key="valor" :value="valor">
          {{ rotulo }}
        </option>
      </select>
    </label>

    <div class="acoes">
      <button type="button" class="editar" @click="emit('editar', equipamento)">Editar</button>
      <button type="button" class="apagar" @click="pedirParaApagar">Apagar</button>
    </div>
  </div>
</template>

<style scoped>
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
.status { font-weight: 700; font-size: 18px; }

.alterar { display: block; margin-top: 12px; font-size: 13px; color: #333; }
.alterar select {
  display: block;
  width: 100%;
  margin-top: 4px;
  padding: 6px 8px;
  border: 1px solid #aaa;
  border-radius: 6px;
  background: #fff;
  color: #1a1a1a;
}

.acoes { display: flex; gap: 8px; margin-top: 12px; }

.editar {
  padding: 6px 12px;
  font-size: 13px;
  font-weight: 600;
  border: 1px solid #1f6feb;
  border-radius: 6px;
  background: transparent;
  color: #1f6feb;
  cursor: pointer;
}
.editar:hover { background: #1f6feb; color: #fff; }

.apagar {
  padding: 6px 12px;
  font-size: 13px;
  font-weight: 600;
  border: 1px solid #d32f2f;
  border-radius: 6px;
  background: transparent;
  color: #d32f2f;
  cursor: pointer;
}
.apagar:hover { background: #d32f2f; color: #fff; }

.verde { background: #d4f4dd; border-left-color: #1f9d4d; }
.amarela { background: #fff3c4; border-left-color: #d9a400; }
.vermelha { background: #ffd6d6; border-left-color: #d32f2f; }
</style>
