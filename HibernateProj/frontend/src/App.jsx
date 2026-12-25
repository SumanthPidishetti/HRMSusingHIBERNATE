import React, { useEffect, useMemo, useState } from 'react';
import {
  Users, UserCheck, Building2, Wallet, Plus, Search, Download,
  LogOut, Eye, Pencil, Trash2, Shield, Database, RotateCcw,
  CheckCircle2, AlertCircle, User, Mail, Phone, MapPin, Calendar,
  Droplet, EyeOff, Menu, X, Lock, Sparkles, ArrowRight
} from 'lucide-react';
import {
  checkBackendStatus, computeStats, deleteEmployee, getEmployeeById,
  getStoredUser, listEmployees, loginEmployee, registerEmployee,
  resetDemoStore, setStoredUser, updateEmployee
} from './services/api.js';
import EmployeeFormModal from './components/EmployeeFormModal.jsx';
import EmployeeDetailModal from './components/EmployeeDetailModal.jsx';

export default function App() {
  const [user, setUser] = useState(() => getStoredUser());
  const [isLiveApi, setIsLiveApi] = useState(false);
  const [employees, setEmployees] = useState([]);
  const [loading, setLoading] = useState(false);
  const [toast, setToast] = useState(null);

  // Filters & navigation
  const [activeTab, setActiveTab] = useState('dashboard');
  const [searchQuery, setSearchQuery] = useState('');
  const [deptFilter, setDeptFilter] = useState('All');
  const [statusFilter, setStatusFilter] = useState('All');
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);

  // Modals
  const [formModal, setFormModal] = useState({ open: false, mode: 'create', data: null });
  const [detailEmployee, setDetailEmployee] = useState(null);
  const [deleteTarget, setDeleteTarget] = useState(null);

  useEffect(() => {
    checkBackendStatus().then(setIsLiveApi);
  }, []);

  useEffect(() => {
    if (user) {
      loadData();
    }
  }, [user?.eno]);

  function notify(message, type = 'success') {
    setToast({ message, type });
    setTimeout(() => setToast(null), 3200);
  }

  async function loadData() {
    setLoading(true);
    try {
      if (user.role?.toUpperCase() === 'HR') {
        const list = await listEmployees();
        setEmployees(list);
      } else {
        const me = await getEmployeeById(user.eno);
        setEmployees([me]);
        setUser(me);
        setStoredUser(me);
      }
    } catch (err) {
      notify(err.message || 'Failed to load data.', 'error');
    } finally {
      setLoading(false);
    }
  }

  function handleLogout() {
    setStoredUser(null);
    setUser(null);
    setEmployees([]);
    setActiveTab('dashboard');
  }

  async function handleSaveEmployee(payload) {
    if (formModal.mode === 'create') {
      await registerEmployee(payload);
      notify(`Employee ${payload.eno} registered successfully.`);
    } else if (formModal.mode === 'self') {
      const updated = await updateEmployee(user.eno, payload);
      setUser(updated);
      setStoredUser(updated);
      notify('Your profile has been updated.');
    } else {
      await updateEmployee(payload.eno, payload);
      notify(`Employee ${payload.eno} updated successfully.`);
    }
    await loadData();
  }

  async function confirmDelete() {
    if (!deleteTarget) return;
    try {
      await deleteEmployee(deleteTarget.eno);
      notify(`Employee ${deleteTarget.eno} deleted.`);
      setDeleteTarget(null);
      await loadData();
    } catch (err) {
      notify(err.message || 'Delete failed.', 'error');
    }
  }

  function exportCsv() {
    const headers = ['Employee ID', 'First Name', 'Last Name', 'Role', 'Department', 'Designation', 'Status', 'Email', 'Work Email', 'Phone', 'Salary'];
    const rows = filteredEmployees.map((e) => [
      e.eno, e.firstName, e.lastName, e.role, e.department, e.designation,
      e.status || 'Active', e.email, e.workEmail, e.phone, e.salary
    ]);
    const csv = [headers, ...rows]
      .map((row) => row.map((cell) => `"${String(cell ?? '').replace(/"/g, '""')}"`).join(','))
      .join('\n');
    const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' });
    const url = URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = 'hrms-employees.csv';
    link.click();
    URL.revokeObjectURL(url);
    notify('Exported employee directory to CSV.');
  }

  const isHR = user?.role?.toUpperCase() === 'HR';
  const stats = useMemo(() => computeStats(employees), [employees]);
  const departmentOptions = useMemo(
    () => ['All', ...Object.keys(stats.departments).sort()],
    [stats.departments]
  );

  const filteredEmployees = useMemo(() => {
    const q = searchQuery.trim().toLowerCase();
    return employees.filter((e) => {
      if (deptFilter !== 'All' && (e.department || 'General') !== deptFilter) return false;
      if (statusFilter !== 'All' && (e.status || 'Active') !== statusFilter) return false;
      if (!q) return true;
      return (
        e.eno?.toLowerCase().includes(q) ||
        `${e.firstName} ${e.lastName}`.toLowerCase().includes(q) ||
        e.designation?.toLowerCase().includes(q) ||
        e.department?.toLowerCase().includes(q) ||
        e.email?.toLowerCase().includes(q) ||
        e.workEmail?.toLowerCase().includes(q)
      );
    });
  }, [employees, searchQuery, deptFilter, statusFilter]);

  if (!user) {
    return (
      <>
        <Toast toast={toast} />
        <AuthScreen
          isLiveApi={isLiveApi}
          onSuccess={(loggedIn) => {
            setUser(loggedIn);
            notify(`Welcome back, ${loggedIn.firstName}!`);
          }}
          onNotify={notify}
        />
      </>
    );
  }

  const navItems = isHR
    ? [
        { id: 'dashboard', label: 'Overview', icon: Sparkles },
        { id: 'directory', label: 'Employees', icon: Users },
        { id: 'profile', label: 'My Profile', icon: User },
      ]
    : [
        { id: 'dashboard', label: 'My Dashboard', icon: Sparkles },
        { id: 'profile', label: 'My Profile', icon: User },
      ];

  return (
    <div className="flex min-h-screen bg-slate-50">
      <Toast toast={toast} />

      {/* Sidebar */}
      <aside className={`fixed inset-y-0 left-0 z-40 flex w-64 flex-col border-r border-slate-200 bg-white transition-transform lg:static lg:translate-x-0 ${mobileMenuOpen ? 'translate-x-0' : '-translate-x-full'}`}>
        <div className="flex items-center justify-between border-b border-slate-100 px-5 py-5">
          <div className="flex items-center gap-2.5">
            <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-gradient-to-br from-indigo-600 to-violet-600 font-bold text-white shadow-sm">
              H
            </div>
            <div>
              <div className="text-sm font-bold text-slate-900">HRMS Portal</div>
              <div className="text-[11px] text-slate-500">HibernateProj v1.0</div>
            </div>
          </div>
          <button onClick={() => setMobileMenuOpen(false)} className="rounded-lg p-1 text-slate-400 lg:hidden">
            <X className="h-5 w-5" />
          </button>
        </div>

        <nav className="flex-1 space-y-1 p-3">
          {navItems.map((item) => {
            const Icon = item.icon;
            const active = activeTab === item.id;
            return (
              <button
                key={item.id}
                onClick={() => { setActiveTab(item.id); setMobileMenuOpen(false); }}
                className={`flex w-full items-center gap-3 rounded-xl px-3.5 py-2.5 text-sm font-medium transition ${
                  active
                    ? 'bg-indigo-50 text-indigo-700'
                    : 'text-slate-600 hover:bg-slate-50 hover:text-slate-900'
                }`}
              >
                <Icon className="h-4 w-4" />
                {item.label}
              </button>
            );
          })}
        </nav>

        <div className="space-y-3 border-t border-slate-100 p-4">
          <div className={`flex items-center gap-2 rounded-xl px-3 py-2 text-xs font-medium ${isLiveApi ? 'bg-emerald-50 text-emerald-700' : 'bg-amber-50 text-amber-700'}`}>
            <Database className="h-3.5 w-3.5 shrink-0" />
            <span>{isLiveApi ? 'Live Hibernate API' : 'Demo Store (Local)'}</span>
          </div>

          <div className="flex items-center gap-3 rounded-xl bg-slate-50 p-2.5">
            <div className="flex h-9 w-9 shrink-0 items-center justify-center rounded-lg bg-indigo-100 text-xs font-bold text-indigo-700">
              {user.firstName?.[0]}{user.lastName?.[0]}
            </div>
            <div className="min-w-0 flex-1">
              <div className="truncate text-xs font-semibold text-slate-900">{user.firstName} {user.lastName}</div>
              <div className="truncate text-[11px] text-slate-500">{user.eno} &bull; {user.role}</div>
            </div>
          </div>

          <button
            onClick={handleLogout}
            className="flex w-full items-center justify-center gap-2 rounded-xl border border-slate-200 bg-white px-3 py-2 text-xs font-semibold text-slate-700 hover:bg-slate-50"
          >
            <LogOut className="h-3.5 w-3.5" /> Sign Out
          </button>
        </div>
      </aside>

      {/* Main content */}
      <div className="flex min-w-0 flex-1 flex-col">
        <header className="glass-panel sticky top-0 z-30 flex items-center justify-between border-b border-slate-200 px-5 py-3.5 lg:px-8">
          <div className="flex items-center gap-3">
            <button onClick={() => setMobileMenuOpen(true)} className="rounded-lg p-1.5 text-slate-600 hover:bg-slate-100 lg:hidden">
              <Menu className="h-5 w-5" />
            </button>
            <div>
              <h1 className="text-base font-semibold text-slate-900 sm:text-lg">
                {activeTab === 'dashboard' && (isHR ? 'HR Analytics Dashboard' : 'Employee Dashboard')}
                {activeTab === 'directory' && 'Employee Directory'}
                {activeTab === 'profile' && 'My Profile'}
              </h1>
              <p className="hidden text-xs text-slate-500 sm:block">
                {isHR ? 'Manage workforce records, departments, and payroll' : 'View your employment record and update personal details'}
              </p>
            </div>
          </div>

          <div className="flex items-center gap-2">
            {!isLiveApi && isHR && (
              <button
                onClick={() => { resetDemoStore(); loadData(); notify('Demo data reset.'); }}
                title="Reset demo records"
                className="hidden items-center gap-1.5 rounded-xl border border-slate-200 bg-white px-3 py-2 text-xs font-medium text-slate-600 hover:bg-slate-50 sm:inline-flex"
              >
                <RotateCcw className="h-3.5 w-3.5" /> Reset Demo
              </button>
            )}
            {isHR && (
              <button
                onClick={() => setFormModal({ open: true, mode: 'create', data: null })}
                className="inline-flex items-center gap-1.5 rounded-xl bg-indigo-600 px-3.5 py-2 text-xs font-semibold text-white shadow-sm hover:bg-indigo-700 sm:text-sm"
              >
                <Plus className="h-4 w-4" /> Add Employee
              </button>
            )}
          </div>
        </header>

        <main className="mx-auto w-full max-w-7xl flex-1 p-5 lg:p-8">
          {loading ? (
            <div className="flex h-64 items-center justify-center text-sm text-slate-500">Loading records...</div>
          ) : isHR && activeTab === 'dashboard' ? (
            <HrDashboard
              stats={stats}
              employees={employees}
              onViewAll={() => setActiveTab('directory')}
              onSelectEmployee={setDetailEmployee}
              onEditEmployee={(e) => setFormModal({ open: true, mode: 'edit', data: e })}
            />
          ) : isHR && activeTab === 'directory' ? (
            <DirectoryView
              employees={filteredEmployees}
              searchQuery={searchQuery}
              setSearchQuery={setSearchQuery}
              deptFilter={deptFilter}
              setDeptFilter={setDeptFilter}
              statusFilter={statusFilter}
              setStatusFilter={setStatusFilter}
              departmentOptions={departmentOptions}
              onExport={exportCsv}
              onView={setDetailEmployee}
              onEdit={(e) => setFormModal({ open: true, mode: 'edit', data: e })}
              onDelete={setDeleteTarget}
            />
          ) : (
            <SelfProfileView
              employee={user}
              onEdit={() => setFormModal({ open: true, mode: 'self', data: user })}
            />
          )}
        </main>
      </div>

      {/* Modals */}
      <EmployeeFormModal
        open={formModal.open}
        mode={formModal.mode}
        initialData={formModal.data}
        onClose={() => setFormModal({ open: false, mode: 'create', data: null })}
        onSubmit={handleSaveEmployee}
      />

      <EmployeeDetailModal
        employee={detailEmployee}
        onClose={() => setDetailEmployee(null)}
        onEdit={isHR ? (e) => setFormModal({ open: true, mode: 'edit', data: e }) : null}
      />

      {deleteTarget && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4 backdrop-blur-xs">
          <div className="w-full max-w-md rounded-2xl bg-white p-6 shadow-2xl">
            <h3 className="text-lg font-semibold text-slate-900">Delete Employee?</h3>
            <p className="mt-2 text-sm text-slate-600">
              Are you sure you want to permanently remove <strong>{deleteTarget.firstName} {deleteTarget.lastName}</strong> ({deleteTarget.eno})?
            </p>
            <div className="mt-6 flex justify-end gap-2">
              <button onClick={() => setDeleteTarget(null)}
                className="rounded-xl border border-slate-300 px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50">
                Cancel
              </button>
              <button onClick={confirmDelete}
                className="rounded-xl bg-rose-600 px-4 py-2 text-sm font-semibold text-white hover:bg-rose-700">
                Delete Record
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

function HrDashboard({ stats, employees, onViewAll, onSelectEmployee, onEditEmployee }) {
  const deptEntries = Object.entries(stats.departments).sort((a, b) => b[1] - a[1]);
  const maxDept = Math.max(1, ...deptEntries.map((d) => d[1]));

  return (
    <div className="space-y-6">
      <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 xl:grid-cols-4">
        <KpiCard icon={Users} label="Total Employees" value={stats.totalEmployees} tone="indigo" />
        <KpiCard icon={UserCheck} label="Active Staff" value={stats.activeEmployees} sub={`${stats.onLeave} on leave`} tone="emerald" />
        <KpiCard icon={Building2} label="Departments" value={deptEntries.length} tone="violet" />
        <KpiCard
          icon={Wallet}
          label="Monthly Payroll"
          value={`₹${Math.round(stats.totalPayroll).toLocaleString('en-IN')}`}
          sub={`Avg ₹${Math.round(stats.averageSalary).toLocaleString('en-IN')}`}
          tone="amber"
        />
      </div>

      <div className="grid grid-cols-1 gap-6 lg:grid-cols-3">
        <section className="rounded-2xl border border-slate-200 bg-white p-6 shadow-xs lg:col-span-1">
          <h2 className="text-sm font-semibold text-slate-900">Headcount by Department</h2>
          <p className="mb-5 text-xs text-slate-500">Live breakdown from EmployeeInfo</p>
          <div className="space-y-4">
            {deptEntries.map(([dept, count]) => (
              <div key={dept}>
                <div className="mb-1 flex justify-between text-xs">
                  <span className="font-medium text-slate-700">{dept}</span>
                  <span className="font-semibold text-slate-900">{count}</span>
                </div>
                <div className="h-2 w-full overflow-hidden rounded-full bg-slate-100">
                  <div
                    className="h-full rounded-full bg-gradient-to-r from-indigo-500 to-violet-500"
                    style={{ width: `${Math.round((count / maxDept) * 100)}%` }}
                  />
                </div>
              </div>
            ))}
          </div>
        </section>

        <section className="rounded-2xl border border-slate-200 bg-white p-6 shadow-xs lg:col-span-2">
          <div className="mb-4 flex items-center justify-between">
            <div>
              <h2 className="text-sm font-semibold text-slate-900">Recent Employees</h2>
              <p className="text-xs text-slate-500">Quick access to profiles and updates</p>
            </div>
            <button onClick={onViewAll} className="inline-flex items-center gap-1 text-xs font-semibold text-indigo-600 hover:text-indigo-700">
              View All <ArrowRight className="h-3.5 w-3.5" />
            </button>
          </div>
          <div className="divide-y divide-slate-100">
            {employees.slice(0, 5).map((e) => (
              <div key={e.eno} className="flex items-center justify-between gap-3 py-3">
                <div className="flex min-w-0 items-center gap-3">
                  <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl bg-slate-100 text-xs font-bold text-slate-700">
                    {e.firstName?.[0]}{e.lastName?.[0]}
                  </div>
                  <div className="min-w-0">
                    <div className="truncate text-sm font-semibold text-slate-900">
                      {e.firstName} {e.lastName} <span className="ml-1 font-mono text-xs font-normal text-slate-400">{e.eno}</span>
                    </div>
                    <div className="truncate text-xs text-slate-500">{e.designation} &bull; {e.department}</div>
                  </div>
                </div>
                <div className="flex items-center gap-2">
                  <StatusBadge status={e.status || 'Active'} />
                  <button onClick={() => onSelectEmployee(e)} className="rounded-lg p-1.5 text-slate-400 hover:bg-slate-100 hover:text-slate-700" title="View">
                    <Eye className="h-4 w-4" />
                  </button>
                  <button onClick={() => onEditEmployee(e)} className="rounded-lg p-1.5 text-slate-400 hover:bg-slate-100 hover:text-indigo-600" title="Edit">
                    <Pencil className="h-4 w-4" />
                  </button>
                </div>
              </div>
            ))}
          </div>
        </section>
      </div>
    </div>
  );
}

function DirectoryView({
  employees, searchQuery, setSearchQuery, deptFilter, setDeptFilter,
  statusFilter, setStatusFilter, departmentOptions, onExport, onView, onEdit, onDelete
}) {
  return (
    <div className="space-y-4">
      <div className="flex flex-col gap-3 rounded-2xl border border-slate-200 bg-white p-4 shadow-xs md:flex-row md:items-center md:justify-between">
        <div className="relative flex-1">
          <Search className="absolute top-1/2 left-3 h-4 w-4 -translate-y-1/2 text-slate-400" />
          <input
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            placeholder="Search by ID, name, designation, email..."
            className="w-full rounded-xl border border-slate-200 bg-slate-50 py-2 pr-3 pl-9 text-sm outline-none focus:border-indigo-500 focus:bg-white focus:ring-3 focus:ring-indigo-500/15"
          />
        </div>
        <div className="flex flex-wrap items-center gap-2">
          <select value={deptFilter} onChange={(e) => setDeptFilter(e.target.value)}
            className="rounded-xl border border-slate-200 bg-white px-3 py-2 text-xs font-medium text-slate-700 outline-none focus:border-indigo-500">
            {departmentOptions.map((d) => <option key={d} value={d}>{d === 'All' ? 'All Departments' : d}</option>)}
          </select>
          <select value={statusFilter} onChange={(e) => setStatusFilter(e.target.value)}
            className="rounded-xl border border-slate-200 bg-white px-3 py-2 text-xs font-medium text-slate-700 outline-none focus:border-indigo-500">
            <option value="All">All Statuses</option>
            <option value="Active">Active</option>
            <option value="On Leave">On Leave</option>
            <option value="Inactive">Inactive</option>
          </select>
          <button onClick={onExport}
            className="inline-flex items-center gap-1.5 rounded-xl border border-slate-200 bg-white px-3 py-2 text-xs font-semibold text-slate-700 hover:bg-slate-50">
            <Download className="h-3.5 w-3.5" /> Export CSV
          </button>
        </div>
      </div>

      <div className="overflow-hidden rounded-2xl border border-slate-200 bg-white shadow-xs">
        <div className="overflow-x-auto">
          <table className="w-full text-left text-sm">
            <thead className="border-b border-slate-200 bg-slate-50 text-xs font-semibold uppercase tracking-wide text-slate-500">
              <tr>
                <th className="px-5 py-3.5">Employee</th>
                <th className="px-4 py-3.5">Department</th>
                <th className="px-4 py-3.5">Contact</th>
                <th className="px-4 py-3.5">Salary</th>
                <th className="px-4 py-3.5">Status</th>
                <th className="px-5 py-3.5 text-right">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {employees.length === 0 ? (
                <tr>
                  <td colSpan={6} className="px-5 py-12 text-center text-sm text-slate-500">
                    No employees match your filters.
                  </td>
                </tr>
              ) : (
                employees.map((e) => (
                  <tr key={e.eno} className="hover:bg-slate-50/70">
                    <td className="px-5 py-3.5">
                      <div className="flex items-center gap-3">
                        <div className="flex h-9 w-9 shrink-0 items-center justify-center rounded-xl bg-indigo-50 text-xs font-bold text-indigo-700">
                          {e.firstName?.[0]}{e.lastName?.[0]}
                        </div>
                        <div>
                          <div className="font-semibold text-slate-900">{e.firstName} {e.lastName}</div>
                          <div className="text-xs text-slate-500"><span className="font-mono">{e.eno}</span> &bull; {e.designation}</div>
                        </div>
                      </div>
                    </td>
                    <td className="px-4 py-3.5">
                      <div className="font-medium text-slate-800">{e.department}</div>
                      <div className="text-xs text-slate-500">{e.role}</div>
                    </td>
                    <td className="px-4 py-3.5 text-xs text-slate-600">
                      <div>{e.workEmail}</div>
                      <div className="text-slate-400">{e.phone}</div>
                    </td>
                    <td className="px-4 py-3.5 font-medium text-slate-900">
                      ₹{Number(e.salary || 0).toLocaleString('en-IN')}
                    </td>
                    <td className="px-4 py-3.5">
                      <StatusBadge status={e.status || 'Active'} />
                    </td>
                    <td className="px-5 py-3.5">
                      <div className="flex justify-end gap-1">
                        <button onClick={() => onView(e)} className="rounded-lg p-1.5 text-slate-400 hover:bg-slate-100 hover:text-slate-700" title="View">
                          <Eye className="h-4 w-4" />
                        </button>
                        <button onClick={() => onEdit(e)} className="rounded-lg p-1.5 text-slate-400 hover:bg-slate-100 hover:text-indigo-600" title="Edit">
                          <Pencil className="h-4 w-4" />
                        </button>
                        <button onClick={() => onDelete(e)} className="rounded-lg p-1.5 text-slate-400 hover:bg-rose-50 hover:text-rose-600" title="Delete">
                          <Trash2 className="h-4 w-4" />
                        </button>
                      </div>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}

function SelfProfileView({ employee, onEdit }) {
  const [showIds, setShowIds] = useState(false);

  return (
    <div className="space-y-6">
      <div className="overflow-hidden rounded-2xl border border-slate-200 bg-white shadow-xs">
        <div className="flex flex-col gap-4 bg-gradient-to-r from-indigo-600 via-indigo-700 to-violet-700 p-6 text-white sm:flex-row sm:items-center sm:justify-between">
          <div className="flex items-center gap-4">
            <div className="flex h-16 w-16 items-center justify-center rounded-2xl bg-white/20 text-2xl font-bold">
              {employee.firstName?.[0]}{employee.lastName?.[0]}
            </div>
            <div>
              <div className="flex items-center gap-2">
                <h2 className="text-xl font-bold">{employee.firstName} {employee.lastName}</h2>
                <span className="rounded-full bg-white/20 px-2.5 py-0.5 font-mono text-xs">{employee.eno}</span>
              </div>
              <p className="text-sm text-indigo-100">{employee.designation} &bull; {employee.department}</p>
            </div>
          </div>
          <button onClick={onEdit}
            className="inline-flex items-center justify-center gap-2 rounded-xl bg-white px-4 py-2 text-sm font-semibold text-indigo-700 shadow-sm hover:bg-indigo-50">
            <Pencil className="h-4 w-4" /> Edit My Profile
          </button>
        </div>

        <div className="grid grid-cols-1 gap-4 p-6 sm:grid-cols-2 lg:grid-cols-3">
          <ProfileField icon={Mail} label="Work Email" value={employee.workEmail} />
          <ProfileField icon={Mail} label="Personal Email" value={employee.email} />
          <ProfileField icon={Phone} label="Phone" value={employee.phone} />
          <ProfileField icon={Calendar} label="DOB / Age" value={`${employee.dob || '—'} (${employee.age} yrs)`} />
          <ProfileField icon={Droplet} label="Blood Group" value={employee.bloodGroup || '—'} />
          <ProfileField icon={Wallet} label="Monthly Salary" value={`₹${Number(employee.salary || 0).toLocaleString('en-IN')}`} />
        </div>
      </div>

      <div className="grid grid-cols-1 gap-6 md:grid-cols-2">
        <div className="rounded-2xl border border-slate-200 bg-white p-6 shadow-xs">
          <div className="mb-4 flex items-center justify-between">
            <h3 className="flex items-center gap-2 text-sm font-semibold text-slate-900">
              <Shield className="h-4 w-4 text-indigo-600" /> Identity & Compliance
            </h3>
            <button onClick={() => setShowIds((s) => !s)} className="flex items-center gap-1 text-xs font-medium text-indigo-600">
              {showIds ? <EyeOff className="h-3.5 w-3.5" /> : <Eye className="h-3.5 w-3.5" />}
              {showIds ? 'Hide' : 'Reveal'}
            </button>
          </div>
          <div className="space-y-3 text-sm">
            <div className="flex justify-between rounded-xl bg-slate-50 px-4 py-3">
              <span className="text-slate-500">Aadhaar</span>
              <span className="font-mono font-semibold text-slate-900">
                {showIds ? employee.aadhaar : `XXXX-XXXX-${String(employee.aadhaar || '').slice(-4)}`}
              </span>
            </div>
            <div className="flex justify-between rounded-xl bg-slate-50 px-4 py-3">
              <span className="text-slate-500">PAN</span>
              <span className="font-mono font-semibold text-slate-900">
                {showIds ? employee.pan : `${String(employee.pan || '').slice(0, 2)}XXXXX${String(employee.pan || '').slice(-3)}`}
              </span>
            </div>
          </div>
        </div>

        <div className="rounded-2xl border border-slate-200 bg-white p-6 shadow-xs">
          <h3 className="mb-4 flex items-center gap-2 text-sm font-semibold text-slate-900">
            <MapPin className="h-4 w-4 text-indigo-600" /> Residential Address
          </h3>
          <p className="rounded-xl bg-slate-50 p-4 text-sm text-slate-700">{employee.address || 'No address provided.'}</p>
        </div>
      </div>
    </div>
  );
}

function AuthScreen({ isLiveApi, onSuccess, onNotify }) {
  const [eno, setEno] = useState('EMP001');
  const [password, setPassword] = useState('hr123456');
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [showRegister, setShowRegister] = useState(false);

  async function handleLogin(e) {
    e.preventDefault();
    setError('');
    setSubmitting(true);
    try {
      const user = await loginEmployee(eno, password);
      onSuccess(user);
    } catch (err) {
      setError(err.message || 'Invalid credentials.');
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <div className="grid min-h-screen lg:grid-cols-2">
      {/* Left branding panel */}
      <div className="hidden flex-col justify-between bg-gradient-to-br from-slate-900 via-indigo-950 to-violet-950 p-12 text-white lg:flex">
        <div className="flex items-center gap-3">
          <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-white/15 font-bold text-white">H</div>
          <span className="text-lg font-bold">HRMS Portal</span>
        </div>

        <div className="max-w-md space-y-5">
          <span className="inline-flex items-center gap-1.5 rounded-full bg-indigo-500/20 px-3 py-1 text-xs font-medium text-indigo-200">
            <Shield className="h-3.5 w-3.5" /> Powered by Java Hibernate &amp; MySQL
          </span>
          <h1 className="text-4xl leading-tight font-bold">
            Modern Workforce Management, Simplified.
          </h1>
          <p className="text-sm leading-relaxed text-slate-300">
            Secure PBKDF2 authentication, role-based HR and Employee portals, instant directory search,
            payroll summaries, and complete CRUD backed by your upgraded HibernateProj engine.
          </p>
          <div className="grid grid-cols-2 gap-3 pt-2">
            <div className="rounded-xl bg-white/10 p-4 backdrop-blur-xs">
              <div className="text-2xl font-bold">HR Portal</div>
              <div className="text-xs text-indigo-200">Directory, CRUD &amp; CSV</div>
            </div>
            <div className="rounded-xl bg-white/10 p-4 backdrop-blur-xs">
              <div className="text-2xl font-bold">Self-Service</div>
              <div className="text-xs text-indigo-200">Profile &amp; ID Vault</div>
            </div>
          </div>
        </div>

        <div className="text-xs text-slate-400">
          HRMS HibernateProj &bull; Local Demo + Live MySQL API Ready
        </div>
      </div>

      {/* Right auth form */}
      <div className="flex items-center justify-center p-6 sm:p-10">
        <div className="w-full max-w-md space-y-6">
          <div className="flex items-center justify-between">
            <div>
              <h2 className="text-2xl font-bold text-slate-900">Sign In</h2>
              <p className="text-sm text-slate-500">Access your HR or Employee workspace</p>
            </div>
            <span className={`rounded-full px-2.5 py-1 text-[11px] font-semibold ${isLiveApi ? 'bg-emerald-50 text-emerald-700' : 'bg-amber-50 text-amber-700'}`}>
              {isLiveApi ? 'Live API' : 'Demo Mode'}
            </span>
          </div>

          {error && (
            <div className="flex items-center gap-2 rounded-xl border border-rose-200 bg-rose-50 px-3.5 py-2.5 text-sm text-rose-700">
              <AlertCircle className="h-4 w-4 shrink-0" />
              <span>{error}</span>
            </div>
          )}

          <form onSubmit={handleLogin} className="space-y-4 rounded-2xl border border-slate-200 bg-white p-6 shadow-xs">
            <div>
              <label className="mb-1.5 block text-xs font-semibold text-slate-700">Employee ID</label>
              <input
                value={eno}
                onChange={(e) => setEno(e.target.value.toUpperCase())}
                placeholder="EMP001"
                required
                className="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 font-mono text-sm outline-none focus:border-indigo-500 focus:ring-3 focus:ring-indigo-500/15"
              />
            </div>
            <div>
              <label className="mb-1.5 block text-xs font-semibold text-slate-700">Password</label>
              <div className="relative">
                <Lock className="absolute top-1/2 left-3.5 h-4 w-4 -translate-y-1/2 text-slate-400" />
                <input
                  type="password"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  placeholder="Enter password"
                  required
                  className="w-full rounded-xl border border-slate-300 py-2.5 pr-3.5 pl-10 text-sm outline-none focus:border-indigo-500 focus:ring-3 focus:ring-indigo-500/15"
                />
              </div>
            </div>
            <button
              type="submit"
              disabled={submitting}
              className="w-full rounded-xl bg-indigo-600 py-2.5 text-sm font-semibold text-white shadow-sm transition hover:bg-indigo-700 disabled:opacity-60"
            >
              {submitting ? 'Signing In...' : 'Sign In'}
            </button>

            <div className="pt-2 text-center text-xs text-slate-500">
              New employee?{' '}
              <button type="button" onClick={() => setShowRegister(true)} className="font-semibold text-indigo-600 hover:text-indigo-700">
                Register an account
              </button>
            </div>
          </form>

          {!isLiveApi && (
            <div className="rounded-2xl border border-slate-200 bg-slate-100/80 p-4">
              <div className="mb-2 text-[11px] font-semibold uppercase tracking-wide text-slate-500">
                Quick Demo Accounts
              </div>
              <div className="grid grid-cols-2 gap-2">
                <button
                  type="button"
                  onClick={() => { setEno('EMP001'); setPassword('hr123456'); }}
                  className="rounded-xl border border-slate-200 bg-white px-3 py-2 text-left text-xs hover:border-indigo-300"
                >
                  <div className="font-semibold text-slate-900">HR Manager</div>
                  <div className="font-mono text-[11px] text-slate-500">EMP001 / hr123456</div>
                </button>
                <button
                  type="button"
                  onClick={() => { setEno('EMP002'); setPassword('emp123456'); }}
                  className="rounded-xl border border-slate-200 bg-white px-3 py-2 text-left text-xs hover:border-indigo-300"
                >
                  <div className="font-semibold text-slate-900">Employee</div>
                  <div className="font-mono text-[11px] text-slate-500">EMP002 / emp123456</div>
                </button>
              </div>
            </div>
          )}
        </div>
      </div>

      <EmployeeFormModal
        open={showRegister}
        mode="create"
        title="Register New Employee Account"
        onClose={() => setShowRegister(false)}
        onSubmit={async (payload) => {
          await registerEmployee(payload);
          setEno(payload.eno);
          setPassword(payload.password);
          onNotify(`Account ${payload.eno} created! You can now sign in.`);
        }}
      />
    </div>
  );
}

function KpiCard({ icon: Icon, label, value, sub, tone = 'indigo' }) {
  const tones = {
    indigo: 'bg-indigo-50 text-indigo-600',
    emerald: 'bg-emerald-50 text-emerald-600',
    violet: 'bg-violet-50 text-violet-600',
    amber: 'bg-amber-50 text-amber-600',
  };
  return (
    <div className="rounded-2xl border border-slate-200 bg-white p-5 shadow-xs">
      <div className="flex items-start justify-between">
        <div>
          <p className="text-xs font-medium text-slate-500">{label}</p>
          <p className="mt-1.5 text-2xl font-bold text-slate-900">{value}</p>
          {sub && <p className="mt-1 text-xs text-slate-500">{sub}</p>}
        </div>
        <div className={`rounded-xl p-2.5 ${tones[tone]}`}>
          <Icon className="h-5 w-5" />
        </div>
      </div>
    </div>
  );
}

function ProfileField({ icon: Icon, label, value }) {
  return (
    <div className="flex items-start gap-3 rounded-xl border border-slate-100 bg-slate-50 p-3.5">
      <Icon className="mt-0.5 h-4 w-4 shrink-0 text-indigo-500" />
      <div className="min-w-0">
        <div className="text-[11px] font-medium text-slate-500">{label}</div>
        <div className="truncate text-sm font-semibold text-slate-900">{value}</div>
      </div>
    </div>
  );
}

function StatusBadge({ status }) {
  const styles = {
    Active: 'bg-emerald-50 text-emerald-700 border-emerald-200',
    'On Leave': 'bg-amber-50 text-amber-700 border-amber-200',
    Inactive: 'bg-slate-100 text-slate-600 border-slate-200',
  };
  return (
    <span className={`inline-flex items-center rounded-full border px-2.5 py-0.5 text-[11px] font-semibold ${styles[status] || styles.Active}`}>
      {status}
    </span>
  );
}

function Toast({ toast }) {
  if (!toast) return null;
  const isError = toast.type === 'error';
  return (
    <div className={`fixed right-5 bottom-5 z-50 flex items-center gap-2 rounded-xl px-4 py-3 text-sm font-medium text-white shadow-xl ${isError ? 'bg-rose-600' : 'bg-slate-900'}`}>
      {isError ? <AlertCircle className="h-4 w-4" /> : <CheckCircle2 className="h-4 w-4 text-emerald-400" />}
      <span>{toast.message}</span>
    </div>
  );
}
