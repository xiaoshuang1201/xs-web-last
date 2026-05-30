const API_BASE = '/api';

export interface Product {
  id: number;
  model: string;
  name: string;
  category: string;
  powerRange: string;
  frequencyRange: string;
  voltage: string;
  description: string;
  features: string;
  specs: string;
  imageUrl: string;
}

export interface ChatResponse {
  reply: string;
  source: string;
  suggestions: string[];
}

export async function fetchProducts(category?: string): Promise<Product[]> {
  const params = category ? `?category=${encodeURIComponent(category)}` : '';
  const res = await fetch(`${API_BASE}/products${params}`);
  if (!res.ok) throw new Error('Failed to fetch products');
  return res.json();
}

export async function fetchProduct(id: number): Promise<Product> {
  const res = await fetch(`${API_BASE}/products/${id}`);
  if (!res.ok) throw new Error('Product not found');
  return res.json();
}

export async function sendChat(message: string, history: { role: string; content: string }[] = []): Promise<ChatResponse> {
  const res = await fetch(`${API_BASE}/chat`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ message, history }),
  });
  if (!res.ok) throw new Error('Chat request failed');
  return res.json();
}

export async function submitInquiry(data: Record<string, string>): Promise<{ message: string }> {
  const res = await fetch(`${API_BASE}/inquiry`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data),
  });
  if (!res.ok) {
    const err = await res.json().catch(() => ({}));
    throw new Error(err.message || '提交失败');
  }
  return res.json();
}

export async function submitRepair(data: Record<string, string>): Promise<{ message: string }> {
  const res = await fetch(`${API_BASE}/repair`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data),
  });
  if (!res.ok) {
    const err = await res.json().catch(() => ({}));
    throw new Error(err.message || '提交失败');
  }
  return res.json();
}
