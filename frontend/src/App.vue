<script setup>
import { onMounted, reactive, ref } from "vue";
import { createSalary, deleteSalary, getSalaries, getSummary, updateSalary, getYearMonths, copyPreviousMonth } from "./api";

const salaries = ref([]);
const summary = ref({ employeeCount: 0, totalSalary: 0, averageSalary: 0 });
const yearMonths = ref([]);
const loading = ref(false);
const filterDepartment = ref("");
const selectedYearMonth = ref("");
const editingId = ref(null);
const errorMessage = ref("");
const successMessage = ref("");

const form = reactive({
  name: "",
  department: "",
  yearMonth: "",
  baseSalary: 0,
  bonus: 0,
  deduction: 0
});

const getCurrentYearMonth = () => {
  const now = new Date();
  const year = now.getFullYear();
  const month = String(now.getMonth() + 1).padStart(2, "0");
  return `${year}-${month}`;
};

const resetForm = () => {
  form.name = "";
  form.department = "";
  form.yearMonth = selectedYearMonth.value || getCurrentYearMonth();
  form.baseSalary = 0;
  form.bonus = 0;
  form.deduction = 0;
  editingId.value = null;
};

const loadData = async () => {
  loading.value = true;
  errorMessage.value = "";
  successMessage.value = "";
  try {
    salaries.value = await getSalaries(filterDepartment.value, selectedYearMonth.value);
    summary.value = await getSummary(selectedYearMonth.value);
    const existingYearMonths = await getYearMonths();
    const currentMonth = getCurrentYearMonth();
    if (!existingYearMonths.includes(currentMonth)) {
      yearMonths.value = [...existingYearMonths, currentMonth].sort();
    } else {
      yearMonths.value = existingYearMonths;
    }
  } catch (error) {
    errorMessage.value = error.message;
  } finally {
    loading.value = false;
  }
};

const handleCopyPreviousMonth = async () => {
  if (!selectedYearMonth.value) {
    errorMessage.value = "请先选择要复制的目标年月";
    return;
  }
  try {
    await copyPreviousMonth(selectedYearMonth.value);
    await loadData();
    successMessage.value = `已成功复制上月数据到 ${selectedYearMonth.value}`;
  } catch (error) {
    errorMessage.value = error.message;
  }
};

const submitForm = async () => {
  errorMessage.value = "";
  successMessage.value = "";
  try {
    const payload = {
      name: (form.name ?? "").trim(),
      department: (form.department ?? "").trim(),
      yearMonth: (form.yearMonth ?? "").trim(),
      baseSalary: Number(form.baseSalary ?? 0),
      bonus: Number(form.bonus ?? 0),
      deduction: Number(form.deduction ?? 0)
    };
    let message = "";
    if (editingId.value) {
      await updateSalary(editingId.value, payload);
      message = "修改成功";
    } else {
      await createSalary(payload);
      message = "新增成功";
    }
    resetForm();
    await loadData();
    successMessage.value = message;
  } catch (error) {
    errorMessage.value = error.message;
  }
};

const editRow = (row) => {
  if (!row) return;
  editingId.value = row.id;
  form.name = row.name ?? "";
  form.department = row.department ?? "";
  form.yearMonth = row.yearMonth ?? "";
  form.baseSalary = row.baseSalary ?? 0;
  form.bonus = row.bonus ?? 0;
  form.deduction = row.deduction ?? 0;
};

const removeRow = async (id) => {
  errorMessage.value = "";
  successMessage.value = "";
  try {
    await deleteSalary(id);
    if (editingId.value === id) resetForm();
    await loadData();
    successMessage.value = "删除成功";
  } catch (error) {
    errorMessage.value = error.message;
  }
};

onMounted(() => {
  selectedYearMonth.value = getCurrentYearMonth();
  resetForm();
  loadData();
});
</script>

<template>
  <main class="container">
    <h1>工资管理系统</h1>

    <section class="summary">
      <div class="card">
        <span>员工数</span>
        <strong>{{ summary.employeeCount }}</strong>
      </div>
      <div class="card">
        <span>工资总额</span>
        <strong>{{ summary.totalSalary.toFixed(2) }}</strong>
      </div>
      <div class="card">
        <span>平均工资</span>
        <strong>{{ summary.averageSalary.toFixed(2) }}</strong>
      </div>
    </section>

    <section class="panel">
      <div class="toolbar">
        <h2>{{ editingId ? "编辑工资记录" : "新增工资记录" }}</h2>
      </div>
      <form @submit.prevent="submitForm" class="form-grid">
        <input v-model="form.name" placeholder="姓名" required />
        <input v-model="form.department" placeholder="部门" required />
        <input v-model="form.yearMonth" type="month" placeholder="年月" required />
        <input v-model.number="form.baseSalary" type="number" min="0" placeholder="基本工资" required />
        <input v-model.number="form.bonus" type="number" min="0" placeholder="奖金" required />
        <input v-model.number="form.deduction" type="number" min="0" placeholder="扣款" required />
        <div class="actions">
          <button type="submit">{{ editingId ? "保存修改" : "新增" }}</button>
          <button v-if="editingId" type="button" class="secondary" @click="resetForm">取消编辑</button>
        </div>
      </form>
    </section>

    <section class="panel">
      <div class="toolbar">
        <h2>工资列表</h2>
        <select v-model="selectedYearMonth" @change="loadData">
          <option value="">全部月份</option>
          <option v-for="ym in yearMonths" :key="ym" :value="ym">{{ ym }}</option>
        </select>
        <input
          v-model="filterDepartment"
          placeholder="按部门筛选（留空显示全部）"
          @keyup.enter="loadData"
        />
        <button @click="loadData">查询</button>
        <button type="button" class="secondary" @click="handleCopyPreviousMonth" :disabled="!selectedYearMonth">
          复制上月数据
        </button>
      </div>

      <p v-if="errorMessage" class="error">{{ errorMessage }}</p>
      <p v-if="successMessage" class="success">{{ successMessage }}</p>
      <p v-if="loading">加载中...</p>

      <table v-if="!loading" class="table">
        <thead>
          <tr>
            <th>ID</th>
            <th>年月</th>
            <th>姓名</th>
            <th>部门</th>
            <th>基本工资</th>
            <th>奖金</th>
            <th>扣款</th>
            <th>实发工资</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="row in salaries" :key="row.id">
            <td>{{ row.id ?? '-' }}</td>
            <td>{{ row.yearMonth ?? '-' }}</td>
            <td>{{ row.name ?? '-' }}</td>
            <td>{{ row.department ?? '-' }}</td>
            <td>{{ row.baseSalary ?? 0 }}</td>
            <td>{{ row.bonus ?? 0 }}</td>
            <td>{{ row.deduction ?? 0 }}</td>
            <td>{{ (row.actualSalary ?? 0).toFixed(2) }}</td>
            <td>
              <button class="small" @click="editRow(row)">编辑</button>
              <button class="small danger" @click="removeRow(row.id)">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
    </section>
  </main>
</template>
