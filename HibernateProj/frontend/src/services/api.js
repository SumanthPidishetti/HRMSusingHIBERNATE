const API_BASE = (import.meta.env.VITE_API_BASE_URL || '').replace(/\/$/, '');
const STORAGE_KEY = 'hrms_demo_employees_v1';
const SESSION_KEY = 'hrms_session_user_v1';

const SEED_EMPLOYEES = [
  {
    eno: 'EMP001',
    firstName: 'Ananya',
    lastName: 'Reddy',
    role: 'HR',
    department: 'Human Resources',
    status: 'Active',
    password: 'hr123456',
    age: 32,
    phone: '9876543210',
    aadhaar: '458912345678',
    pan: 'ABCDE1234F',
    designation: 'HR Manager',
    email: 'ananya.reddy@gmail.com',
    workEmail: 'ananya.reddy@company.com',
    bloodGroup: 'O+',
    dob: '1994-05-14',
    gender: 'Female',
    salary: 92000,
    address: 'Madhapur, Hyderabad, Telangana',
  },
  {
    eno: 'EMP002',
    firstName: 'Sumanth',
    lastName: 'Pidishetti',
    role: 'Employee',
    department: 'Engineering',
    status: 'Active',
    password: 'emp123456',
    age: 26,
    phone: '9848012345',
    aadhaar: '678923451234',
    pan: 'BCDEF2345G',
    designation: 'Software Engineer',
    email: 'sumanth.p@gmail.com',
    workEmail: 'sumanth.p@company.com',
    bloodGroup: 'B+',
    dob: '2000-02-18',
    gender: 'Male',
    salary: 78000,
    address: 'Sanjeev Reddy Nagar, Hyderabad',
  },
  {
    eno: 'EMP003',
    firstName: 'Rohan',
    lastName: 'Kulkarni',
    role: 'Employee',
    department: 'Data & AI',
    status: 'Active',
    password: 'emp123456',
    age: 29,
    phone: '9912345678',
    aadhaar: '567812349876',
    pan: 'CDEFG3456H',
    designation: 'Data Analyst',
    email: 'rohan.k@gmail.com',
    workEmail: 'rohan.k@company.com',
    bloodGroup: 'A+',
    dob: '1997-08-22',
    gender: 'Male',
    salary: 84000,
    address: 'Gachibowli, Hyderabad',
  },
  {
    eno: 'EMP004',
    firstName: 'Meera',
    lastName: 'Nair',
    role: 'Employee',
    department: 'Finance',
    status: 'On Leave',
    password: 'emp123456',
    age: 35,
    phone: '9701234567',
    aadhaar: '345678901234',
    pan: 'DEFGH4567J',
    designation: 'Senior Accountant',
    email: 'meera.nair@gmail.com',
    workEmail: 'meera.nair@company.com',
    bloodGroup: 'AB+',
    dob: '1991-11-03',
    gender: 'Female',
    salary: 74000,
    address: 'Banjara Hills, Hyderabad',
  },
  {
    eno: 'EMP005',
    firstName: 'Vikram',
    lastName: 'Menon',
    role: 'Employee',
    department: 'Engineering',
    status: 'Active',
    password: 'emp123456',
    age: 31,
    phone: '9654321987',
    aadhaar: '789012345678',
    pan: 'EFGHJ5678K',
    designation: 'Backend Developer',
    email: 'vikram.menon@gmail.com',
    workEmail: 'vikram.menon@company.com',
    bloodGroup: 'O-',
    dob: '1995-03-27',
    gender: 'Male',
    salary: 88000,
    address: 'Kondapur, Hyderabad',
  },
  {
    eno: 'EMP006',
    firstName: 'Priya',
    lastName: 'Sharma',
    role: 'Employee',
    department: 'Operations',
    status: 'Active',
    password: 'emp123456',
    age: 28,
    phone: '9550098765',
    aadhaar: '234567890123',
    pan: 'FGHJK6789L',
    designation: 'Operations Lead',
    email: 'priya.sharma@gmail.com',
    workEmail: 'priya.sharma@company.com',
    bloodGroup: 'A-',
    dob: '1998-09-10',
    gender: 'Female',
    salary: 69000,
    address: 'Jubilee Hills, Hyderabad',
  },
];

let liveApiAvailable = null;

function sanitize(emp) {
  if (!emp) return null;
  const { password, ...safe } = emp;
  return safe;
}

function readDemoStore() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(SEED_EMPLOYEES));
      return [...SEED_EMPLOYEES];
    }
    return JSON.parse(raw);
  } catch {
    return [...SEED_EMPLOYEES];
  }
}

function writeDemoStore(list) {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(list));
}

export async function checkBackendStatus() {
  if (liveApiAvailable !== null) return liveApiAvailable;
  if (!API_BASE && typeof window !== 'undefined' && window.location.hostname.endsWith('github.io')) {
    liveApiAvailable = false;
    return false;
  }
  try {
    const controller = new AbortController();
    const timer = setTimeout(() => controller.abort(), 1200);
    const res = await fetch(`${API_BASE}/api/health`, { signal: controller.signal });
    clearTimeout(timer);
    liveApiAvailable = res.ok;
  } catch {
    liveApiAvailable = false;
  }
  return liveApiAvailable;
}

export function resetDemoStore() {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(SEED_EMPLOYEES));
}

export function getStoredUser() {
  try {
    const raw = localStorage.getItem(SESSION_KEY);
    return raw ? JSON.parse(raw) : null;
  } catch {
    return null;
  }
}

export function setStoredUser(user) {
  if (user) localStorage.setItem(SESSION_KEY, JSON.stringify(sanitize(user)));
  else localStorage.removeItem(SESSION_KEY);
}

export async function loginEmployee(eno, password) {
  const isLive = await checkBackendStatus();
  const normalizedId = eno.trim().toUpperCase();

  if (isLive) {
    const res = await fetch(`${API_BASE}/api/auth/login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ eno: normalizedId, password }),
    });
    const data = await res.json();
    if (!res.ok || !data.success) throw new Error(data.error || 'Login failed.');
    setStoredUser(data.user);
    return data.user;
  }

  const list = readDemoStore();
  const found = list.find((e) => e.eno === normalizedId && e.password === password);
  if (!found) throw new Error('Invalid Employee ID or password.');
  const safe = sanitize(found);
  setStoredUser(safe);
  return safe;
}

export async function registerEmployee(payload) {
  const isLive = await checkBackendStatus();
  const normalized = {
    ...payload,
    eno: (payload.eno || '').trim().toUpperCase(),
    pan: (payload.pan || '').trim().toUpperCase(),
    age: Number(payload.age),
    salary: Number(payload.salary),
    department: payload.department || 'Engineering',
    status: payload.status || 'Active',
  };

  if (isLive) {
    const res = await fetch(`${API_BASE}/api/auth/register`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(normalized),
    });
    const data = await res.json();
    if (!res.ok || !data.success) throw new Error(data.error || 'Registration failed.');
    return data.user;
  }

  const list = readDemoStore();
  if (list.some((e) => e.eno === normalized.eno)) {
    throw new Error(`Employee ${normalized.eno} already exists.`);
  }
  list.push(normalized);
  writeDemoStore(list);
  return sanitize(normalized);
}

export async function listEmployees() {
  const isLive = await checkBackendStatus();
  if (isLive) {
    const res = await fetch(`${API_BASE}/api/employees`);
    const data = await res.json();
    if (!res.ok) throw new Error(data.error || 'Failed to load employees.');
    return data.employees || [];
  }
  return readDemoStore().map(sanitize).sort((a, b) => a.eno.localeCompare(b.eno));
}

export async function getEmployeeById(eno) {
  const isLive = await checkBackendStatus();
  const id = eno.trim().toUpperCase();
  if (isLive) {
    const res = await fetch(`${API_BASE}/api/employees/${encodeURIComponent(id)}`);
    const data = await res.json();
    if (!res.ok) throw new Error(data.error || 'Employee not found.');
    return data.employee;
  }
  const found = readDemoStore().find((e) => e.eno === id);
  if (!found) throw new Error(`Employee not found: ${id}`);
  return sanitize(found);
}

export async function updateEmployee(eno, patch) {
  const isLive = await checkBackendStatus();
  const id = eno.trim().toUpperCase();
  const cleaned = {
    ...patch,
    eno: id,
    age: patch.age !== undefined ? Number(patch.age) : undefined,
    salary: patch.salary !== undefined ? Number(patch.salary) : undefined,
  };

  if (isLive) {
    const res = await fetch(`${API_BASE}/api/employees/${encodeURIComponent(id)}`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(cleaned),
    });
    const data = await res.json();
    if (!res.ok || !data.success) throw new Error(data.error || 'Update failed.');
    return data.employee;
  }

  const list = readDemoStore();
  const idx = list.findIndex((e) => e.eno === id);
  if (idx === -1) throw new Error(`Employee not found: ${id}`);
  const next = { ...list[idx], ...cleaned };
  if (!patch.password) next.password = list[idx].password;
  list[idx] = next;
  writeDemoStore(list);
  return sanitize(next);
}

export async function deleteEmployee(eno) {
  const isLive = await checkBackendStatus();
  const id = eno.trim().toUpperCase();
  if (isLive) {
    const res = await fetch(`${API_BASE}/api/employees/${encodeURIComponent(id)}`, {
      method: 'DELETE',
    });
    const data = await res.json();
    if (!res.ok || !data.success) throw new Error(data.error || 'Delete failed.');
    return true;
  }

  const list = readDemoStore();
  const filtered = list.filter((e) => e.eno !== id);
  if (filtered.length === list.length) throw new Error(`Employee not found: ${id}`);
  writeDemoStore(filtered);
  return true;
}

export function computeStats(employees) {
  const totalEmployees = employees.length;
  const activeEmployees = employees.filter((e) => (e.status || 'Active') === 'Active').length;
  const onLeave = employees.filter((e) => e.status === 'On Leave').length;
  const totalPayroll = employees.reduce((sum, e) => sum + (Number(e.salary) || 0), 0);
  const averageSalary = totalEmployees > 0 ? totalPayroll / totalEmployees : 0;
  const departments = {};
  for (const e of employees) {
    const dept = e.department || 'General';
    departments[dept] = (departments[dept] || 0) + 1;
  }
  return { totalEmployees, activeEmployees, onLeave, totalPayroll, averageSalary, departments };
}
