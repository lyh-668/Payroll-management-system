<script setup>
import { onMounted, reactive, ref } from "vue";
import { createSalary, deleteSalary, getSalaries, getSummary, updateSalary } from "./api";

const salaries = ref([]);
const summary = ref({ employeeCount: 0, totalSalary: 0, averageSalary: 0 });
const loading = ref(false);
const filterDepartment = ref("");
const editingId = ref(null);
const errorMessage = ref("");

const form = reactive({
  name: "",
  department: "",
  baseSalary: 0,
  bonus: 0,
  deduction: 0
});

const resetForm = () => {
  form.name = "";
  form.department = "";
  form.baseSalary = 0;
  form.bonus = 0;
  form.deduction = 0;
  editingId.value = null;
};

const loadData = async () => {
  loading.value = true;
  errorMessage.value = "";
  try {
    salaries.value = await getSalaries(filterDepartment.value);
    summary.value = await getSummary();
  } catch (error) {
    errorMessage.value = error.message;
  } finally {
    loading.value = false;
  }
};

const submitForm = async () => {
  errorMessage.value = "";
  try {
    const payload = {
      name: form.name.trim(),
      department: form.department.trim(),
      baseSalary: Number(form.baseSalary),
      bonus: Number(form.bonus),
      deduction: Number(form.deduction)
    };
    if (editingId.value) {
      await updateSalary(editingId.value, payload);
    } else {
      await createSalary(payload);
    }
    resetForm();
    await loadData();
  } catch (error) {
    errorMessage.value = error.message;
  }
};

const editRow = (row) => {
  editingId.value = row.id;
  form.name = row.name;
  form.department = row.department;
  form.baseSalary = row.baseSalary;
  form.bonus = row.bonus;
  form.deduction = row.deduction;
};

const removeRow = async (id) => {
  errorMessage.value = "";
  try {
    await deleteSalary(id);
    if (editingId.value === id) resetForm();
    await loadData();
  } catch (error) {
    errorMessage.value = error.message;
  }
};

onMounted(loadData);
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
      <h2>{{ editingId ? "编辑工资记录" : "新增工资记录" }}</h2>
      <form @submit.prevent="submitForm" class="form-grid">
        <input v-model="form.name" placeholder="姓名" required />
        <input v-model="form.department" placeholder="部门" required />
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
        <input
          v-model="filterDepartment"
          placeholder="按部门筛选（留空显示全部）"
          @keyup.enter="loadData"
        />
        <button @click="loadData">查询</button>
      </div>

      <p v-if="errorMessage" class="error">{{ errorMessage }}</p>
      <p v-if="loading">加载中...</p>

      <table v-if="!loading" class="table">
        <thead>
          <tr>
            <th>ID</th>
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
            <td>{{ row.id }}</td>
            <td>{{ row.name }}</td>
            <td>{{ row.department }}</td>
            <td>{{ row.baseSalary }}</td>
            <td>{{ row.bonus }}</td>
            <td>{{ row.deduction }}</td>
            <td>{{ row.actualSalary.toFixed(2) }}</td>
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
