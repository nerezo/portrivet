<script setup lang="ts">
const config = useRuntimeConfig()

const KNOWN_SAMPLE = () => JSON.stringify(
  {
    status: 'DELIVERED',
    reference: 'SHP-123',
    location: 'Lelystad',
    timestamp: new Date().toISOString()
  },
  null,
  2
)

const UNKNOWN_SAMPLE = () => JSON.stringify(
  {
    event: 'delivered',
    shipmentId: 'ORD-9981',
    city: 'Almere',
    eventTime: new Date().toISOString()
  },
  null,
  2
)

const partnerCode = ref('AMEX')
const rawMessage = ref(KNOWN_SAMPLE())
const loading = ref(false)

type ResultKind = 'created' | 'pending' | 'rejected' | 'error'

const result = ref<{ kind: ResultKind; status: number; body: any } | null>(null)

function kindForStatus(status: number, body: any): ResultKind {
  if (status === 201) return 'created'
  if (status === 202) return 'pending'
  if (body?.mappingRuleId) return 'pending'
  return 'error'
}

async function submit() {
  loading.value = true
  result.value = null
  try {
    const response = await $fetch.raw('/api/messages/ingest', {
      baseURL: config.public.apiBase,
      method: 'POST',
      body: {
        partnerCode: partnerCode.value,
        rawMessage: rawMessage.value
      }
    })
    result.value = {
      kind: kindForStatus(response.status, response._data),
      status: response.status,
      body: response._data
    }
  } catch (e: any) {
    result.value = {
      kind: 'error',
      status: e?.response?.status ?? 0,
      body: e?.data ?? { message: e?.message ?? 'Unknown error' }
    }
  } finally {
    loading.value = false
  }
}

function resultTitle(kind: ResultKind) {
  return {
    created: '201 Created — event saved',
    pending: '202 Accepted — waiting for human approval',
    rejected: 'Mapping rejected',
    error: 'Error'
  }[kind]
}

function resultClass(kind: ResultKind) {
  return {
    created: 'result-panel result-success',
    pending: 'result-panel result-pending',
    rejected: 'result-panel result-error',
    error: 'result-panel result-error'
  }[kind]
}
</script>

<template>
  <div>
    <div class="page-header">
      <h1>Ingest Test</h1>
      <p>
        Call <code>POST /api/messages/ingest</code> directly and see the deterministic adapter,
        agent-assisted mapping, and pending-approval flows live.
      </p>
    </div>

    <div class="card form-card">
      <div class="field">
        <label for="partnerCode">Partner Code</label>
        <input id="partnerCode" v-model="partnerCode" type="text" placeholder="AMEX" />
      </div>

      <div class="field">
        <label for="rawMessage">Raw Message</label>
        <textarea id="rawMessage" v-model="rawMessage" rows="10" spellcheck="false" />
      </div>

      <div class="sample-buttons">
        <button class="btn" type="button" @click="rawMessage = KNOWN_SAMPLE()">
          Known format sample
        </button>
        <button class="btn" type="button" @click="rawMessage = UNKNOWN_SAMPLE()">
          Unknown format sample (triggers the agent)
        </button>
      </div>

      <button class="btn btn-primary" :disabled="loading" @click="submit">
        {{ loading ? 'Sending…' : 'Send' }}
      </button>
    </div>

    <div v-if="result" :class="resultClass(result.kind)">
      <div class="result-title">{{ resultTitle(result.kind) }}</div>
      <pre class="json">{{ JSON.stringify(result.body, null, 2) }}</pre>
    </div>
  </div>
</template>

<style scoped>
.form-card {
  display: flex;
  flex-direction: column;
  gap: 1rem;
  margin-bottom: 1.25rem;
}

.field textarea,
.field input {
  width: 100%;
}

.field textarea {
  font-family: ui-monospace, monospace;
  resize: vertical;
}

.sample-buttons {
  display: flex;
  gap: 0.5rem;
  flex-wrap: wrap;
}

.result-panel {
  border-radius: 12px;
  padding: 1rem 1.2rem;
  border: 1px solid var(--border);
}

.result-title {
  font-weight: 700;
  margin-bottom: 0.6rem;
  font-size: 0.92rem;
}

.result-success {
  background: var(--green-bg);
}
.result-success .result-title {
  color: var(--green-text);
}

.result-pending {
  background: var(--amber-bg);
}
.result-pending .result-title {
  color: var(--amber-text);
}

.result-error {
  background: var(--red-bg);
}
.result-error .result-title {
  color: var(--red-text);
}

.result-panel pre.json {
  background: rgba(0, 0, 0, 0.08);
}
</style>
