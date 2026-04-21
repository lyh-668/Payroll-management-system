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

export function getSalaries(department) {
  const query = department ? `?department=${encodeURIComponent(department)}` : "";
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

export function getSummary() {
  return request(`${BASE_URL}/summary`);
}
