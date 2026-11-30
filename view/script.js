const API_URL = "http://localhost:8080";

const feedback = document.querySelector("#feedback");
const shelterForm = document.querySelector("#shelter-form");
const shelterList = document.querySelector("#shelter-list");
const addressSelect = document.querySelector("#shelter-address");
const cancelEditButton = document.querySelector("#cancel-edit");
const saveShelterButton = document.querySelector("#save-shelter");
const loginForm = document.querySelector("#login-form");
const registerForm = document.querySelector("#register-form");
const registerPrompt = document.querySelector("#register-prompt");
const addressSection = document.querySelector("#address-section");
const shelterFormSection = document.querySelector("#shelter-form-section");
const shelterListSection = document.querySelector("#shelter-list-section");
const passwordSection = document.querySelector("#password-section");
const passwordForm = document.querySelector("#password-form");
const loggedUser = document.querySelector("#logged-user");
let authToken = localStorage.getItem("hydrosysToken") ?? "";
let currentUser = null;

function showFeedback(message, isError = false) {
  feedback.textContent = message;
  feedback.className = `alert ${isError ? "alert-danger" : "alert-success"}`;
}

function endSession() {
  authToken = "";
  currentUser = null;
  localStorage.removeItem("hydrosysToken");
  localStorage.removeItem("hydrosysUser");
  loginForm.classList.remove("d-none");
  registerForm.classList.add("d-none");
  registerPrompt.classList.remove("d-none");
  loggedUser.classList.add("d-none");
  passwordSection.classList.add("d-none");
  passwordForm.reset();
  addressSection.classList.add("d-none");
  shelterFormSection.classList.add("d-none");
  shelterListSection.classList.add("d-none");
  shelterList.replaceChildren();
}

function startSession(user, token) {
  if (!user.id) throw new Error("A resposta de login não contém o identificador do usuário.");
  authToken = token;
  currentUser = user;
  localStorage.setItem("hydrosysToken", token);
  localStorage.setItem("hydrosysUser", JSON.stringify(user));
  loginForm.classList.add("d-none");
  registerForm.classList.add("d-none");
  registerPrompt.classList.add("d-none");
  loggedUser.textContent = `Conectado como ${user.nome} (${user.perfil}).`;
  loggedUser.classList.remove("d-none");
  passwordSection.classList.remove("d-none");
  const canManage = ["ADMIN", "GESTOR_ABRIGO"].includes(user.perfil);
  addressSection.classList.toggle("d-none", user.perfil !== "ADMIN");
  shelterFormSection.classList.toggle("d-none", !canManage);
  shelterListSection.classList.remove("d-none");
}

async function request(path, options = {}) {
  const response = await fetch(`${API_URL}${path}`, {
    ...options,
    headers: {
      ...(options.body ? { "Content-Type": "application/json" } : {}),
      ...(authToken ? { Authorization: `Bearer ${authToken}` } : {}),
      ...options.headers
    }
  });

  if (!response.ok) {
    let detail = `Erro HTTP ${response.status}`;
    try {
      const body = await response.json();
      detail = body.detail || body.message || body.error || detail;
    } catch {
      // Mantém a mensagem HTTP quando a resposta não contém JSON.
    }
    if (response.status === 401) {
      endSession();
      window.location.replace("index.html");
    }
    throw new Error(detail);
  }

  if (response.status === 204) return null;
  return response.json();
}

function addCell(row, value) {
  const cell = document.createElement("td");
  cell.textContent = value ?? "-";
  row.append(cell);
  return cell;
}

async function loadAddresses(selectedId = "") {
  const addresses = await request("/endereco");
  addressSelect.replaceChildren(new Option("Selecione um endereço", ""));
  addresses.forEach((address) => {
    const option = new Option(
      `${address.bairro} — ${address.rua} (${address.latitude}, ${address.longitude})`,
      address.id
    );
    option.selected = address.id === selectedId;
    addressSelect.add(option);
  });
}

async function loadShelters() {
  shelterList.replaceChildren();
  const shelters = await request("/abrigo");
  const canManage = ["ADMIN", "GESTOR_ABRIGO"].includes(currentUser?.perfil);

  if (shelters.length === 0) {
    const row = document.createElement("tr");
    const cell = addCell(row, "Nenhum abrigo cadastrado.");
    cell.colSpan = 6;
    cell.className = "text-secondary";
    shelterList.append(row);
    return;
  }

  shelters.forEach((shelter) => {
    const row = document.createElement("tr");
    addCell(row, shelter.nome);
    addCell(row, shelter.bairro);
    addCell(row, `${shelter.ocupacaoAtual} / ${shelter.capacidadeTotal}`);
    addCell(row, shelter.ativo ? "Ativo" : "Inativo");
    addCell(row, shelter.enderecoBairro && shelter.enderecoRua
      ? `${shelter.enderecoBairro} — ${shelter.enderecoRua}`
      : "-");

    const actions = document.createElement("td");
    if (canManage) {
      const editButton = document.createElement("button");
      editButton.type = "button";
      editButton.className = "btn btn-sm btn-outline-primary me-2";
      editButton.textContent = "Editar";
      editButton.addEventListener("click", () => editShelter(shelter));

      const deleteButton = document.createElement("button");
      deleteButton.type = "button";
      deleteButton.className = "btn btn-sm btn-outline-danger";
      deleteButton.textContent = "Excluir";
      deleteButton.addEventListener("click", () => deleteShelter(shelter));

      actions.append(editButton, deleteButton);
    }
    row.append(actions);
    shelterList.append(row);
  });
}

async function refreshPage() {
  try {
    const requests = [loadShelters()];
    if (["ADMIN", "GESTOR_ABRIGO"].includes(currentUser?.perfil)) requests.push(loadAddresses());
    await Promise.all(requests);
  } catch (error) {
    showFeedback(`Não foi possível carregar os dados: ${error.message}`, true);
  }
}

async function authenticate(email, senha) {
  const response = await fetch(`${API_URL}/login`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ email, senha })
  });
  if (!response.ok) {
    let detail = `Erro HTTP ${response.status}`;
    try {
      const body = await response.json();
      detail = body.error || body.detail || detail;
    } catch {
      // Mantém a mensagem HTTP quando a resposta não contém JSON.
    }
    throw new Error(detail);
  }
  const authorization = response.headers.get("Authorization");
  if (!authorization?.startsWith("Bearer ")) {
    throw new Error("A API não retornou o token JWT no cabeçalho Authorization.");
  }
  const user = await response.json();
  startSession(user, authorization.substring(7));
}

loginForm.addEventListener("submit", async (event) => {
  event.preventDefault();
  const form = new FormData(loginForm);
  try {
    await authenticate(form.get("email"), form.get("senha"));
    loginForm.reset();
    window.location.replace("dashboard.html");
  } catch (error) {
    showFeedback(`Não foi possível entrar: ${error.message}`, true);
  }
});

document.querySelector("#show-register").addEventListener("click", () => {
  loginForm.classList.add("d-none");
  registerPrompt.classList.add("d-none");
  registerForm.classList.remove("d-none");
});

document.querySelector("#cancel-register").addEventListener("click", () => {
  registerForm.reset();
  registerForm.classList.add("d-none");
  registerPrompt.classList.remove("d-none");
  loginForm.classList.remove("d-none");
});

registerForm.addEventListener("submit", async (event) => {
  event.preventDefault();
  const form = new FormData(registerForm);
  const email = form.get("email");
  const senha = form.get("senha");
  if (senha !== form.get("confirmarSenha")) {
    showFeedback("A confirmação da senha não confere.", true);
    return;
  }

  try {
    await request("/usuario", {
      method: "POST",
      body: JSON.stringify({ nome: form.get("nome"), email, senha })
    });
    await authenticate(email, senha);
    registerForm.reset();
    window.location.replace("dashboard.html");
  } catch (error) {
    showFeedback(`Não foi possível concluir o cadastro: ${error.message}`, true);
  }
});

passwordForm.addEventListener("submit", async (event) => {
  event.preventDefault();
  const form = new FormData(passwordForm);
  const senha = form.get("senha");
  if (senha !== form.get("confirmarSenha")) {
    showFeedback("A confirmação da nova senha não confere.", true);
    return;
  }

  try {
    await request(`/usuario/${currentUser.id}`, {
      method: "PUT",
      body: JSON.stringify({ senhaAtual: form.get("senhaAtual"), senha })
    });
    await authenticate(currentUser.email, senha);
    passwordForm.reset();
    showFeedback("Senha alterada com sucesso.");
  } catch (error) {
    showFeedback(`Não foi possível alterar a senha: ${error.message}`, true);
  }
});

function resetShelterForm() {
  shelterForm.reset();
  document.querySelector("#shelter-id").value = "";
  document.querySelector("#shelter-occupancy").value = "0";
  document.querySelector("#shelter-active").checked = true;
  saveShelterButton.textContent = "Cadastrar abrigo";
  cancelEditButton.classList.add("d-none");
}

async function editShelter(shelter) {
  document.querySelector("#shelter-id").value = shelter.id;
  document.querySelector("#shelter-name").value = shelter.nome;
  document.querySelector("#shelter-neighborhood").value = shelter.bairro;
  document.querySelector("#shelter-capacity").value = shelter.capacidadeTotal;
  document.querySelector("#shelter-occupancy").value = shelter.ocupacaoAtual;
  document.querySelector("#shelter-active").checked = shelter.ativo;
  await loadAddresses(shelter.enderecoId ?? "");
  saveShelterButton.textContent = "Salvar alterações";
  cancelEditButton.classList.remove("d-none");
  shelterForm.scrollIntoView({ behavior: "smooth" });
}

document.querySelector("#address-form").addEventListener("submit", async (event) => {
  event.preventDefault();
  const addressForm = event.currentTarget;
  const form = new FormData(addressForm);
  const address = {
    bairro: form.get("bairro"),
    rua: form.get("rua"),
    latitude: Number(form.get("latitude")),
    longitude: Number(form.get("longitude"))
  };

  try {
    await request("/endereco", { method: "POST", body: JSON.stringify(address) });
    addressForm.reset();
    await loadAddresses();
    showFeedback("Endereço cadastrado com sucesso.");
  } catch (error) {
    showFeedback(`Não foi possível cadastrar o endereço: ${error.message}`, true);
  }
});

shelterForm.addEventListener("submit", async (event) => {
  event.preventDefault();
  const form = new FormData(shelterForm);
  const id = document.querySelector("#shelter-id").value;
  const shelter = {
    nome: form.get("nome"),
    bairro: form.get("bairro"),
    capacidadeTotal: Number(form.get("capacidadeTotal")),
    ocupacaoAtual: Number(form.get("ocupacaoAtual")),
    ativo: document.querySelector("#shelter-active").checked,
    enderecoId: form.get("enderecoId")
  };

  try {
    await request(id ? `/abrigo/${id}` : "/abrigo", {
      method: id ? "PUT" : "POST",
      body: JSON.stringify(shelter)
    });
    resetShelterForm();
    await loadShelters();
    showFeedback(id ? "Abrigo atualizado com sucesso." : "Abrigo cadastrado com sucesso.");
  } catch (error) {
    showFeedback(`Não foi possível salvar o abrigo: ${error.message}`, true);
  }
});

async function deleteShelter(shelter) {
  if (!window.confirm(`Deseja excluir o abrigo "${shelter.nome}"?`)) return;

  try {
    await request(`/abrigo/${shelter.id}`, { method: "DELETE" });
    await loadShelters();
    showFeedback("Abrigo excluído com sucesso.");
  } catch (error) {
    showFeedback(`Não foi possível excluir o abrigo: ${error.message}`, true);
  }
}

cancelEditButton.addEventListener("click", resetShelterForm);
document.querySelector("#refresh").addEventListener("click", refreshPage);
document.querySelector("#logout").addEventListener("click", () => {
  endSession();
  window.location.replace("index.html");
});

try {
  const savedUser = localStorage.getItem("hydrosysUser");
  if (authToken && savedUser) {
    startSession(JSON.parse(savedUser), authToken);
    if (window.location.hash !== "#dashboard") {
      window.history.replaceState(null, "", "index.html#dashboard");
    }
    refreshPage();
  } else {
    endSession();
    if (window.location.hash === "#dashboard") {
      window.location.replace("index.html");
    }
  }
} catch (error) {
  endSession();
  if (window.location.hash === "#dashboard") {
    window.location.replace("index.html");
  }
  showFeedback("Sessão local inválida. Entre novamente.", true);
}
