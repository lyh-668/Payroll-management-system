const BASE_URL = "http://localhost:8080/api/salaries";

async function request(url, options) {
  const response = await fetch(url, options);
  if (response.status === 204) return null;
  const data = await response.json();
  if (!response.ok) {
    throw new Error(data.message || "请求失败");
  }
  return data;
}

export function getSalaries(department, yearMonth) {
  const params = [];
  if (department) params.push(`department=${encodeURIComponent(department)}`);
  if (yearMonth) params.push(`yearMonth=${encodeURIComponent(yearMonth)}`);
  const query = params.length > 0 ? `?${params.join("&")}` : "";
  return request(`${BASE_URL}${query}`);
}

export function createSalary(payload) {
  return request(BASE_URL, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(payload)
  });
}

export function updateSalary(id, payload) {
  return request(`${BASE_URL}/${id}`, {
    method: "PUT",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(payload)
  });
}

export function deleteSalary(id) {
  return request(`${BASE_URL}/${id}`, {
    method: "DELETE"
  });
}

export function getSummary(yearMonth) {
  const query = yearMonth ? `?yearMonth=${encodeURIComponent(yearMonth)}` : "";
  return request(`${BASE_URL}/summary${query}`);
}

export function getYearMonths() {
  return request(`${BASE_URL}/year-months`);
}

export function copyPreviousMonth(yearMonth) {
  return request(`${BASE_URL}/copy-previous`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ yearMonth })
  });
}
