import { useState, type FormEvent } from 'react';
import { submitInquiry } from '../lib/api';

interface FieldErrors {
  name?: string;
  phone?: string;
  description?: string;
}

export default function InquiryForm() {
  const [form, setForm] = useState({ productModel: '', name: '', phone: '', company: '', description: '' });
  const [errors, setErrors] = useState<FieldErrors>({});
  const [status, setStatus] = useState<'idle' | 'loading' | 'success' | 'error'>('idle');
  const [message, setMessage] = useState('');

  function validate(): boolean {
    const errs: FieldErrors = {};
    if (!form.name || form.name.length < 2) errs.name = '请输入真实姓名（至少2个字符）';
    if (!/^1[3-9]\d{9}$/.test(form.phone)) errs.phone = '请输入正确的手机号码';
    if (!form.description || form.description.length < 10) errs.description = '请至少输入10个字描述您的需求';
    setErrors(errs);
    return Object.keys(errs).length === 0;
  }

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    if (!validate()) return;

    setStatus('loading');
    try {
      const res = await submitInquiry(form);
      setStatus('success');
      setMessage(res.message || '提交成功！我们会在24小时内联系您。');
    } catch (err: any) {
      setStatus('error');
      setMessage(err.message || '提交失败，请检查填写内容后重试');
    }
  }

  if (status === 'success') {
    return (
      <div className="text-center py-16">
        <div className="text-5xl mb-4">✅</div>
        <h3 className="text-xl font-bold text-green-600 mb-2">提交成功！</h3>
        <p className="text-gray-500">{message}</p>
      </div>
    );
  }

  return (
    <form onSubmit={handleSubmit} className="max-w-lg mx-auto space-y-5">
      <div>
        <label className="block text-sm font-medium text-gray-700 mb-1">关注产品（可选）</label>
        <select
          value={form.productModel}
          onChange={e => setForm({ ...form, productModel: e.target.value })}
          className="w-full border rounded-lg px-4 py-2.5 focus:ring-2 focus:ring-primary/20 focus:border-primary outline-none"
        >
          <option value="">请选择</option>
          <option value="XD-IGBT-100">XD-IGBT-100 (100kW)</option>
          <option value="XD-IGBT-250">XD-IGBT-250 (250kW)</option>
          <option value="XD-IGBT-500">XD-IGBT-500 (500kW)</option>
          <option value="other">其他/待定</option>
        </select>
      </div>

      <div>
        <label className="block text-sm font-medium text-gray-700 mb-1">姓名 *</label>
        <input type="text" value={form.name} onChange={e => setForm({ ...form, name: e.target.value })}
          className="w-full border rounded-lg px-4 py-2.5 focus:ring-2 focus:ring-primary/20 focus:border-primary outline-none" placeholder="您的姓名" maxLength={20} />
        {errors.name && <p className="text-red-500 text-xs mt-1">{errors.name}</p>}
      </div>

      <div>
        <label className="block text-sm font-medium text-gray-700 mb-1">手机号码 *</label>
        <input type="tel" value={form.phone} onChange={e => setForm({ ...form, phone: e.target.value })}
          className="w-full border rounded-lg px-4 py-2.5 focus:ring-2 focus:ring-primary/20 focus:border-primary outline-none" placeholder="11位手机号码" maxLength={11} />
        {errors.phone && <p className="text-red-500 text-xs mt-1">{errors.phone}</p>}
      </div>

      <div>
        <label className="block text-sm font-medium text-gray-700 mb-1">公司名称（可选）</label>
        <input type="text" value={form.company} onChange={e => setForm({ ...form, company: e.target.value })}
          className="w-full border rounded-lg px-4 py-2.5 focus:ring-2 focus:ring-primary/20 focus:border-primary outline-none" placeholder="您的公司" maxLength={50} />
      </div>

      <div>
        <label className="block text-sm font-medium text-gray-700 mb-1">需求描述 *</label>
        <textarea value={form.description} onChange={e => setForm({ ...form, description: e.target.value })}
          className="w-full border rounded-lg px-4 py-2.5 focus:ring-2 focus:ring-primary/20 focus:border-primary outline-none"
          rows={4} placeholder="请描述您的需求，至少10个字..." maxLength={500} />
        <div className="flex justify-between mt-1">
          {errors.description && <p className="text-red-500 text-xs">{errors.description}</p>}
          <p className="text-xs text-gray-400 ml-auto">{form.description.length}/500</p>
        </div>
      </div>

      {status === 'error' && (
        <div className="bg-red-50 text-red-600 px-4 py-3 rounded-lg text-sm">{message}</div>
      )}

      <button type="submit" disabled={status === 'loading'}
        className="w-full bg-accent text-white py-3 rounded-lg font-semibold hover:bg-accent-dark transition-colors disabled:opacity-50">
        {status === 'loading' ? '正在提交...' : '提交询价'}
      </button>
    </form>
  );
}
