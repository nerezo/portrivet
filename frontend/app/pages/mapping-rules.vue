<script setup lang="ts">
type MappingRuleStatus = 'PROPOSED' | 'APPROVED' | 'REJECTED'

interface MappingRule {
  id: string
  partnerCode: string
  sourceFormat: string
  messageFingerprint: string
  fieldMapping: Record<string, string>
  status: MappingRuleStatus
  proposedBy: string
  approvedAt: string | null
}

const config = useRuntimeConfig()

const statusFilter = ref<MappingRuleStatus | 'ALL'>('ALL')
const rules = ref<MappingRule[]>([])
const loading = ref(false)
const errorMessage = ref('')
const actingOn = ref<string | null>(null)

const filters: Array<{ label: string; value: MappingRuleStatus | 'ALL' }> = [
  { label: 'All', value: 'ALL' },
  { label: 'Pending', value: 'PROPOSED' },
  { label: 'Approved', value: 'APPROVED' },
  { label: 'Rejected', value: 'REJECTED' }
]

async function load() {
  loading.value = true
  errorMessage.value = ''
  try {
    rules.value = await $fetch<MappingRule[]>('/api/mapping-rules', {
      baseURL: config.public.apiBase,
      query: statusFilter.value === 'ALL' ? {} : { status: statusFilter.value }
    })
  } catch (e: any) {
    errorMessage.value = e?.data?.message ?? e?.message ?? 'Failed to load mapping rules'
  } finally {
    loading.value = false
  }
}

async function act(rule: MappingRule, action: 'approve' | 'reject') {
  actingOn.value = rule.id
  errorMessage.value = ''
  try {
    await $fetch(`/api/mapping-rules/${rule.id}/${action}`, {
      baseURL: config.public.apiBase,
      method: 'POST'
    })
    await load()
  } catch (e: any) {
    errorMessage.value = e?.data?.message ?? e?.message ?? `Failed to ${action} the rule`
  } finally {
    actingOn.value = null
  }
}

function badgeClass(status: MappingRuleStatus) {
  return {
    PROPOSED: 'badge badge-proposed',
    APPROVED: 'badge badge-approved',
    REJECTED: 'badge badge-rejected'
  }[status]
}

function statusLabel(status: MappingRuleStatus) {
  return {
    PROPOSED: 'Pending',
    APPROVED: 'Approved',
    REJECTED: 'Rejected'
  }[status]
}

onMounted(load)
watch(statusFilter, load)
</script>

<template>
  <div>
    <div class="page-header">
      <h1>Mapping Rules</h1>
      <p>Review, approve, or reject the field mappings proposed by the agent.</p>
    </div>

    <div class="filters">
      <button
        v-for="f in filters"
        :key="f.value"
        class="btn"
        :class="{ 'btn-primary': statusFilter === f.value }"
        @click="statusFilter = f.value"
      >
        {{ f.label }}
      </button>
      <button class="btn" style="margin-left: auto" :disabled="loading" @click="load">
        {{ loading ? 'Loading…' : 'Refresh' }}
      </button>
    </div>

    <p v-if="errorMessage" class="error-banner">{{ errorMessage }}</p>

    <p v-if="!loading && rules.length === 0" class="empty-state">
      No mapping rules match this filter.
    </p>

    <div class="rule-list">
      <div v-for="rule in rules" :key="rule.id" class="card rule-card">
        <div class="rule-card-header">
          <div>
            <strong>{{ rule.partnerCode }}</strong>
            <span class="text-muted"> · {{ rule.sourceFormat }} · proposed by: {{ rule.proposedBy }}</span>
          </div>
          <span :class="badgeClass(rule.status)">{{ statusLabel(rule.status) }}</span>
        </div>

        <table class="mapping-table">
          <thead>
            <tr>
              <th>Canonical field</th>
              <th>Source field in message</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="(sourceKey, canonicalField) in rule.fieldMapping" :key="canonicalField">
              <td>{{ canonicalField }}</td>
              <td><code>{{ sourceKey }}</code></td>
            </tr>
          </tbody>
        </table>

        <div class="rule-card-footer">
          <span class="fingerprint" :title="rule.messageFingerprint">
            fingerprint: {{ rule.messageFingerprint.slice(0, 12) }}…
          </span>
          <span v-if="rule.approvedAt" class="text-muted">
            approved: {{ new Date(rule.approvedAt).toLocaleString() }}
          </span>
          <div class="rule-actions" v-if="rule.status === 'PROPOSED'">
            <button
              class="btn btn-approve"
              :disabled="actingOn === rule.id"
              @click="act(rule, 'approve')"
            >
              Approve
            </button>
            <button
              class="btn btn-reject"
              :disabled="actingOn === rule.id"
              @click="act(rule, 'reject')"
            >
              Reject
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.filters {
  display: flex;
  gap: 0.5rem;
  margin-bottom: 1.1rem;
  flex-wrap: wrap;
}

.error-banner {
  background: var(--red-bg);
  color: var(--red-text);
  padding: 0.6rem 0.9rem;
  border-radius: 8px;
  font-size: 0.88rem;
  margin-bottom: 1rem;
}

.empty-state {
  color: var(--text-muted);
  font-size: 0.9rem;
}

.rule-list {
  display: flex;
  flex-direction: column;
  gap: 0.9rem;
}

.rule-card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 0.75rem;
}

.text-muted {
  color: var(--text-muted);
  font-size: 0.85rem;
}

.mapping-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 0.85rem;
  margin-bottom: 0.85rem;
}

.mapping-table th {
  text-align: left;
  color: var(--text-muted);
  font-weight: 600;
  padding: 0.3rem 0.5rem 0.3rem 0;
  border-bottom: 1px solid var(--border);
}

.mapping-table td {
  padding: 0.3rem 0.5rem 0.3rem 0;
  border-bottom: 1px solid var(--border);
}

.mapping-table code {
  background: var(--gray-bg);
  padding: 0.1rem 0.4rem;
  border-radius: 4px;
}

.rule-card-footer {
  display: flex;
  align-items: center;
  gap: 1rem;
  flex-wrap: wrap;
}

.fingerprint {
  font-size: 0.78rem;
  color: var(--text-muted);
  font-family: ui-monospace, monospace;
}

.rule-actions {
  margin-left: auto;
  display: flex;
  gap: 0.5rem;
}
</style>
