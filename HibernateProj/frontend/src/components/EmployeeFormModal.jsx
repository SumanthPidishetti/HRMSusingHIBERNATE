import React, { useEffect, useState } from 'react';
import { X, AlertCircle } from 'lucide-react';

const EMPTY = {
  eno: '',
  firstName: '',
  lastName: '',
  role: 'Employee',
  department: 'Engineering',
  status: 'Active',
  password: '',
  age: 26,
  phone: '',
  aadhaar: '',
  pan: '',
  designation: '',
  email: '',
  workEmail: '',
  bloodGroup: 'O+',
  dob: '',
  gender: 'Male',
  salary: '',
  address: '',
};

const DEPARTMENTS = ['Engineering', 'Human Resources', 'Data & AI', 'Finance', 'Operations', 'Marketing', 'General'];
const BLOOD_GROUPS = ['A+', 'A-', 'B+', 'B-', 'AB+', 'AB-', 'O+', 'O-'];

export default function EmployeeFormModal({ open, mode = 'create', initialData = null, onClose, onSubmit, title }) {
  const [form, setForm] = useState(EMPTY);
  const [error, setError] = useState('');
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    if (open) {
      setError('');
      setForm(initialData ? { ...EMPTY, ...initialData, password: '' } : EMPTY);
    }
  }, [open, initialData]);

  if (!open) return null;

  const isEdit = mode === 'edit';
  const isSelf = mode === 'self';

  function update(key, value) {
    setForm((prev) => ({ ...prev, [key]: value }));
  }

  function validate() {
    if (!isEdit && !isSelf && !/^EMP\d{3}$/.test(form.eno.trim().toUpperCase())) {
      return 'Employee ID must match EMP000 format (e.g., EMP007).';
    }
    if (!form.firstName.trim() || !form.lastName.trim()) {
      return 'First and Last Name are required.';
    }
    if (!isEdit && !isSelf && form.password.length < 6) {
      return 'Password must be at least 6 characters.';
    }
    if ((isEdit || isSelf) && form.password && form.password.length < 6) {
      return 'New password must be at least 6 characters.';
    }
    const ageNum = Number(form.age);
    if (Number.isNaN(ageNum) || ageNum < 18 || ageNum > 65) {
      return 'Age must be between 18 and 65.';
    }
    if (!/^\d{10}$/.test(String(form.phone).trim())) {
      return 'Phone number must be exactly 10 digits.';
    }
    if (!isSelf) {
      if (!/^\d{12}$/.test(String(form.aadhaar).trim())) {
        return 'Aadhaar number must be exactly 12 digits.';
      }
      if (!/^[A-Z]{5}[0-9]{4}[A-Z]$/.test(form.pan.trim().toUpperCase())) {
        return 'PAN must match format ABCDE1234F.';
      }
      if (!form.designation.trim()) {
        return 'Designation is required.';
      }
      if (form.salary === '' || Number(form.salary) < 0) {
        return 'Salary must be a non-negative number.';
      }
    }
    const emailRe = /^[\w.-]+@[\w.-]+\.[a-zA-Z]{2,}$/;
    if (!emailRe.test(form.email.trim())) return 'Enter a valid personal email address.';
    if (!isSelf && !emailRe.test(form.workEmail.trim())) return 'Enter a valid work email address.';
    return '';
  }

  async function handleSubmit(e) {
    e.preventDefault();
    const validationError = validate();
    if (validationError) {
      setError(validationError);
      return;
    }
    setSaving(true);
    setError('');
    try {
      await onSubmit({
        ...form,
        eno: form.eno.trim().toUpperCase(),
        pan: form.pan.trim().toUpperCase(),
        age: Number(form.age),
        salary: form.salary !== '' ? Number(form.salary) : undefined,
      });
      onClose();
    } catch (err) {
      setError(err.message || 'Unable to save employee.');
    } finally {
      setSaving(false);
    }
  }

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4 backdrop-blur-xs">
      <div className="flex max-h-[90vh] w-full max-w-2xl flex-col overflow-hidden rounded-2xl bg-white shadow-2xl">
        <div className="flex items-center justify-between border-b border-slate-200 px-6 py-4">
          <div>
            <h2 className="text-lg font-semibold text-slate-900">
              {title || (isEdit ? `Edit Employee (${form.eno})` : isSelf ? 'Edit My Profile' : 'Register New Employee')}
            </h2>
            <p className="text-xs text-slate-500">Validated against HRMS Hibernate rules</p>
          </div>
          <button onClick={onClose} className="rounded-lg p-1.5 text-slate-400 hover:bg-slate-100 hover:text-slate-600">
            <X className="h-5 w-5" />
          </button>
        </div>

        <form onSubmit={handleSubmit} className="flex-1 overflow-y-auto px-6 py-5">
          {error && (
            <div className="mb-4 flex items-center gap-2 rounded-xl border border-rose-200 bg-rose-50 px-3.5 py-2.5 text-sm text-rose-700">
              <AlertCircle className="h-4 w-4 shrink-0" />
              <span>{error}</span>
            </div>
          )}

          <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
            <Field label="Employee ID (EMP000)" value={form.eno} disabled={isEdit || isSelf} placeholder="EMP007"
              onChange={(v) => update('eno', v.toUpperCase())} required />
            <Field label={isEdit || isSelf ? 'New Password (optional)' : 'Password (min 6 chars)'}
              type="password" value={form.password} placeholder={isEdit || isSelf ? 'Leave blank to keep current' : '••••••'}
              onChange={(v) => update('password', v)} required={!isEdit && !isSelf} />

            <Field label="First Name" value={form.firstName} onChange={(v) => update('firstName', v)} required />
            <Field label="Last Name" value={form.lastName} onChange={(v) => update('lastName', v)} required />

            {!isSelf && (
              <>
                <Select label="Role" value={form.role} options={['Employee', 'HR']} onChange={(v) => update('role', v)} />
                <Select label="Department" value={form.department} options={DEPARTMENTS} onChange={(v) => update('department', v)} />
                <Field label="Designation" value={form.designation} placeholder="Software Engineer"
                  onChange={(v) => update('designation', v)} required />
                <Select label="Status" value={form.status} options={['Active', 'On Leave', 'Inactive']}
                  onChange={(v) => update('status', v)} />
              </>
            )}

            <Field label="Age (18-65)" type="number" value={form.age} onChange={(v) => update('age', v)} required />
            <Field label="Phone (10 digits)" value={form.phone} placeholder="9876543210"
              onChange={(v) => update('phone', v.replace(/\D/g, '').slice(0, 10))} required />

            <Field label="Personal Email" type="email" value={form.email} placeholder="name@gmail.com"
              onChange={(v) => update('email', v)} required />

            {!isSelf && (
              <>
                <Field label="Work Email" type="email" value={form.workEmail} placeholder="name@company.com"
                  onChange={(v) => update('workEmail', v)} required />
                <Field label="Aadhaar (12 digits)" value={form.aadhaar} placeholder="123456789012"
                  onChange={(v) => update('aadhaar', v.replace(/\D/g, '').slice(0, 12))} required />
                <Field label="PAN (ABCDE1234F)" value={form.pan} placeholder="ABCDE1234F"
                  onChange={(v) => update('pan', v.toUpperCase().slice(0, 10))} required />
                <Field label="Date of Birth" type="date" value={form.dob} onChange={(v) => update('dob', v)} />
                <Select label="Gender" value={form.gender} options={['Male', 'Female', 'Other']}
                  onChange={(v) => update('gender', v)} />
                <Select label="Blood Group" value={form.bloodGroup} options={BLOOD_GROUPS}
                  onChange={(v) => update('bloodGroup', v)} />
                <Field label="Monthly Salary (INR)" type="number" value={form.salary} placeholder="75000"
                  onChange={(v) => update('salary', v)} required />
              </>
            )}

            <div className="sm:col-span-2">
              <label className="mb-1 block text-xs font-medium text-slate-700">Address</label>
              <textarea
                rows={2}
                value={form.address}
                onChange={(e) => update('address', e.target.value)}
                placeholder="City, State, Postal Code"
                className="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm text-slate-900 outline-none transition focus:border-indigo-500 focus:ring-3 focus:ring-indigo-500/15"
              />
            </div>
          </div>

          <div className="mt-6 flex items-center justify-end gap-3 border-t border-slate-100 pt-4">
            <button type="button" onClick={onClose}
              className="rounded-xl border border-slate-300 bg-white px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50">
              Cancel
            </button>
            <button type="submit" disabled={saving}
              className="rounded-xl bg-indigo-600 px-5 py-2 text-sm font-semibold text-white shadow-sm hover:bg-indigo-700 disabled:opacity-60">
              {saving ? 'Saving...' : isEdit || isSelf ? 'Save Changes' : 'Register Employee'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}

function Field({ label, value, onChange, type = 'text', placeholder = '', required = false, disabled = false }) {
  return (
    <div>
      <label className="mb-1 block text-xs font-medium text-slate-700">
        {label} {required && <span className="text-rose-500">*</span>}
      </label>
      <input
        type={type}
        value={value ?? ''}
        disabled={disabled}
        required={required}
        placeholder={placeholder}
        onChange={(e) => onChange(e.target.value)}
        className="w-full rounded-xl border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900 outline-none transition focus:border-indigo-500 focus:ring-3 focus:ring-indigo-500/15 disabled:bg-slate-100 disabled:text-slate-500"
      />
    </div>
  );
}

function Select({ label, value, options, onChange }) {
  return (
    <div>
      <label className="mb-1 block text-xs font-medium text-slate-700">{label}</label>
      <select
        value={value}
        onChange={(e) => onChange(e.target.value)}
        className="w-full rounded-xl border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900 outline-none transition focus:border-indigo-500 focus:ring-3 focus:ring-indigo-500/15"
      >
        {options.map((opt) => (
          <option key={opt} value={opt}>{opt}</option>
        ))}
      </select>
    </div>
  );
}
