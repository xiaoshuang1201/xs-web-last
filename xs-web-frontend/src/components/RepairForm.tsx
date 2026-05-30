import { useState, type FormEvent } from 'react';
import { submitRepair } from '../lib/api';

interface FieldErrors {
  name?: string;
  phone?: string;
  deviceModel?: string;
  description?: string;
  purchaseDate?: string;
}

export default function RepairForm() {
  const [form, setForm] = useState({ name: '', phone: '', deviceModel: '', purchaseDate: '', description: '' });
  const [errors, setErrors] = useState<FieldErrors>({});
  const [status, setStatus] = useState<'idle' | 'loading' | 'success' | 'error'>('idle');
  const [message, setMessage] = useState('');

  function validate(): boolean {
    const errs: FieldErrors = {};
    if (!form.name || form.name.length < 2) errs.name = '请输入真实姓名';
    if (!/^1[3-9]\d{9}$/.test(form.phone)) errs.phone = '请输入正确的手机号码';
    if (!form.deviceModel) errs.deviceModel = '请选择设备型号';
    if (!form.description || form.description.length < 20) errs.description = '请至少输入20个字描述故障现象';
    if (form.purchaseDate && new Date(form.purchaseDate) > new Date()) errs.purchaseDate = '购买日期不能是未来日期';
    setErrors(errs);
    return Object.keys(errs).length === 0;
  }

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    if (!validate()) return;

    setStatus('loading');
    try {
      const res = await submitRepair(form);
      setStatus('success');
      setMessage(res.message || '报修提交成功！我们会在2小时内联系您。');
    } catch (err: any) {
      setStatus('error');
      setMessage(err.message || '提交失败，请重试');
    }
  }

  if (status === 'success') {
    return (
      <div className="text-center py-16">
        <div className="text-5xl mb-4">✅</div>
        <h3 className="text-xl font-bold text-green-600 mb-2">报修已提交</h3>
        <p className="text-gray-500">{message}</p>
      </div>
    );
  }

  return (
    <form onSubmit={handleSubmit} className="max-w-lg mx-auto space-y-5">
      <div>
        <label className="block text-sm font-medium text-gray-700 mb-1">姓名 *</label>
        <input type="text" value={form.name} onChange={e => setForm({ ...form, name: e.target.value })}
          className="w-full border rounded-lg px-4 py-2.5 focus:ring-2 focus:ring-primary/20 focus:border-primary outline-none" maxLength={20} />
        {errors.name && <p className="text-red-500 text-xs mt-1">{errors.name}</p>}
      </div>

      <div>
        <label className="block text-sm font-medium text-gray-700 mb-1">手机号码 *</label>
        <input type="tel" value={form.phone} onChange={e => setForm({ ...form, phone: e.target.value })}
          className="w-full border rounded-lg px-4 py-2.5 focus:ring-2 focus:ring-primary/20 focus:border-primary outline-none" maxLength={11} />
        {errors.phone && <p className="text-red-500 text-xs mt-1">{errors.phone}</p>}
      </div>

      <div>
        <label className="block text-sm font-medium text-gray-700 mb-1">设备型号 *</label>
        <select value={form.deviceModel} onChange={e => setForm({ ...form, deviceModel: e.target.value })}
          className="w-full border rounded-lg px-4 py-2.5 focus:ring-2 focus:ring-primary/20 focus:border-primary outline-none">
          <option value="">请选择</option>
          <option value="XD-IGBT-100">XD-IGBT-100</option>
          <option value="XD-IGBT-250">XD-IGBT-250</option>
          <option value="XD-IGBT-500">XD-IGBT-500</option>
          <option value="XD-IGBT-1000">XD-IGBT-1000</option>
          <option value="XD-IGBT-2000">XD-IGBT-2000</option>
          <option value="other">其他型号</option>
        </select>
        {errors.deviceModel && <p className="text-red-500 text-xs mt-1">{errors.deviceModel}</p>}
      </div>

      <div>
        <label className="block text-sm font-medium text-gray-700 mb-1">购买日期（可选）</label>
        <input type="date" value={form.purchaseDate} onChange={e => setForm({ ...form, purchaseDate: e.target.value })}
          className="w-full border rounded-lg px-4 py-2.5 focus:ring-2 focus:ring-primary/20 focus:border-primary outline-none" max={new Date().toISOString().split('T')[0]} />
        {errors.purchaseDate && <p className="text-red-500 text-xs mt-1">{errors.purchaseDate}</p>}
      </div>

      <div>
        <label className="block text-sm font-medium text-gray-700 mb-1">故障描述 *</label>
        <textarea value={form.description} onChange={e => setForm({ ...form, description: e.target.value })}
          className="w-full border rounded-lg px-4 py-2.5 focus:ring-2 focus:ring-primary/20 focus:border-primary outline-none"
          rows={4} placeholder="请详细描述故障现象，至少20个字..." maxLength={500} />
        <div className="flex justify-between mt-1">
          {errors.description && <p className="text-red-500 text-xs">{errors.description}</p>}
          <p className="text-xs text-gray-400 ml-auto">{form.description.length}/500</p>
        </div>
      </div>

      {status === 'error' && (
        <div className="bg-red-50 text-red-600 px-4 py-3 rounded-lg text-sm">{message}</div>
      )}

      <button type="submit" disabled={status === 'loading'}
        className="w-full bg-primary text-white py-3 rounded-lg font-semibold hover:bg-primary-dark transition-colors disabled:opacity-50">
        {status === 'loading' ? '正在提交...' : '提交报修'}
      </button>
    </form>
  );
}
