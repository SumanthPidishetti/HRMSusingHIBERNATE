import React, { useState } from 'react';
import { X, Mail, Phone, MapPin, Shield, Eye, EyeOff, Calendar, Droplet, Briefcase } from 'lucide-react';

export default function EmployeeDetailModal({ employee, onClose, onEdit }) {
  const [showSensitive, setShowSensitive] = useState(false);

  if (!employee) return null;

  const initials = `${employee.firstName?.[0] || ''}${employee.lastName?.[0] || ''}`.toUpperCase();
  const maskedAadhaar = employee.aadhaar
    ? `XXXX-XXXX-${String(employee.aadhaar).slice(-4)}`
    : 'N/A';
  const maskedPan = employee.pan
    ? `${employee.pan.slice(0, 2)}XXXXX${employee.pan.slice(-3)}`
    : 'N/A';

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4 backdrop-blur-xs">
      <div className="w-full max-w-xl overflow-hidden rounded-2xl bg-white shadow-2xl">
        <div className="relative bg-gradient-to-r from-indigo-600 to-violet-600 px-6 py-6 text-white">
          <button onClick={onClose} className="absolute top-4 right-4 rounded-lg p-1.5 text-white/80 hover:bg-white/15 hover:text-white">
            <X className="h-5 w-5" />
          </button>
          <div className="flex items-center gap-4">
            <div className="flex h-16 w-16 items-center justify-center rounded-2xl bg-white/20 text-xl font-bold backdrop-blur-xs">
              {initials}
            </div>
            <div>
              <div className="flex items-center gap-2">
                <h2 className="text-xl font-semibold">{employee.firstName} {employee.lastName}</h2>
                <span className="rounded-full bg-white/20 px-2.5 py-0.5 text-xs font-medium">{employee.eno}</span>
              </div>
              <p className="text-sm text-indigo-100">{employee.designation} &bull; {employee.department}</p>
              <div className="mt-2 flex gap-2 text-xs">
                <span className="rounded-full bg-emerald-400/25 px-2.5 py-0.5 font-medium text-emerald-50">
                  {employee.status || 'Active'}
                </span>
                <span className="rounded-full bg-white/15 px-2.5 py-0.5 font-medium">{employee.role}</span>
              </div>
            </div>
          </div>
        </div>

        <div className="space-y-5 p-6">
          <div className="grid grid-cols-1 gap-3 sm:grid-cols-2">
            <InfoItem icon={Mail} label="Work Email" value={employee.workEmail} />
            <InfoItem icon={Mail} label="Personal Email" value={employee.email} />
            <InfoItem icon={Phone} label="Phone" value={employee.phone} />
            <InfoItem icon={Calendar} label="Date of Birth / Age" value={`${employee.dob || '—'} (${employee.age} yrs)`} />
            <InfoItem icon={Droplet} label="Blood Group" value={employee.bloodGroup || '—'} />
            <InfoItem icon={Briefcase} label="Monthly Salary" value={`₹${Number(employee.salary || 0).toLocaleString('en-IN')}`} />
          </div>

          <div className="rounded-xl border border-slate-200 bg-slate-50 p-4">
            <div className="mb-2 flex items-center justify-between">
              <div className="flex items-center gap-1.5 text-xs font-semibold uppercase tracking-wide text-slate-500">
                <Shield className="h-3.5 w-3.5" /> Identity Documents
              </div>
              <button
                onClick={() => setShowSensitive((s) => !s)}
                className="flex items-center gap-1 text-xs font-medium text-indigo-600 hover:text-indigo-700"
              >
                {showSensitive ? <EyeOff className="h-3.5 w-3.5" /> : <Eye className="h-3.5 w-3.5" />}
                {showSensitive ? 'Hide' : 'Reveal'}
              </button>
            </div>
            <div className="grid grid-cols-2 gap-3 text-sm">
              <div>
                <div className="text-xs text-slate-500">Aadhaar</div>
                <div className="font-mono font-medium text-slate-800">
                  {showSensitive ? employee.aadhaar : maskedAadhaar}
                </div>
              </div>
              <div>
                <div className="text-xs text-slate-500">PAN</div>
                <div className="font-mono font-medium text-slate-800">
                  {showSensitive ? employee.pan : maskedPan}
                </div>
              </div>
            </div>
          </div>

          <div className="flex items-start gap-2.5 text-sm text-slate-600">
            <MapPin className="mt-0.5 h-4 w-4 shrink-0 text-slate-400" />
            <span>{employee.address || 'No address recorded'}</span>
          </div>

          <div className="flex justify-end gap-2 border-t border-slate-100 pt-4">
            <button onClick={onClose}
              className="rounded-xl border border-slate-300 px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50">
              Close
            </button>
            {onEdit && (
              <button onClick={() => { onClose(); onEdit(employee); }}
                className="rounded-xl bg-indigo-600 px-4 py-2 text-sm font-semibold text-white hover:bg-indigo-700">
                Edit Employee
              </button>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}

function InfoItem({ icon: Icon, label, value }) {
  return (
    <div className="flex items-start gap-2.5 rounded-xl border border-slate-100 bg-slate-50/70 p-3">
      <Icon className="mt-0.5 h-4 w-4 shrink-0 text-indigo-500" />
      <div className="min-w-0">
        <div className="text-[11px] font-medium text-slate-500">{label}</div>
        <div className="truncate text-sm font-medium text-slate-900">{value}</div>
      </div>
    </div>
  );
}
