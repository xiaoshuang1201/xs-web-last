import { useState } from 'react';

export default function CompareBar() {
  const [items, setItems] = useState<string[]>([]);

  if (items.length < 2) return null;

  return (
    <div className="fixed bottom-0 left-0 right-0 bg-white border-t shadow-lg z-40 py-3 px-4">
      <div className="max-w-7xl mx-auto flex items-center justify-between">
        <div className="flex items-center gap-4">
          <span className="font-medium">已选 {items.length} 款产品</span>
          {items.map((item, i) => (
            <span key={i} class="bg-gray-100 px-3 py-1 rounded text-sm">{item}</span>
          ))}
        </div>
        <div className="flex gap-3">
          <button className="text-sm text-gray-500 hover:text-red-500">清空</button>
          <button className="bg-primary text-white px-6 py-2 rounded-lg text-sm font-semibold">开始对比</button>
        </div>
      </div>
    </div>
  );
}
