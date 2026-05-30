import { useState, useRef, useEffect, type FormEvent } from 'react';
import { sendChat } from '../lib/api';

interface Message {
  role: 'user' | 'assistant';
  content: string;
  source?: string;
  suggestions?: string[];
}

const QUICK_QUESTIONS = [
  'IGBT中频炉有什么优势？',
  '售后服务包括哪些？',
  '如何询价？',
];

interface Props {
  fullPage?: boolean;
}

export default function ChatWindow({ fullPage = false }: Props) {
  const [messages, setMessages] = useState<Message[]>([
    { role: 'assistant', content: '您好！我是新鼎电炉智能助手 👋\n可以问我：产品参数、选型建议、售后流程、询价方式…', suggestions: QUICK_QUESTIONS },
  ]);
  const [input, setInput] = useState('');
  const [loading, setLoading] = useState(false);
  const bottomRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages]);

  async function handleSend(e?: FormEvent) {
    e?.preventDefault();
    if (!input.trim() || loading) return;

    const userMsg = input.trim();
    setInput('');
    setMessages(prev => [...prev, { role: 'user', content: userMsg }]);
    setLoading(true);

    try {
      const history = messages
        .filter(m => !m.suggestions)
        .map(m => ({ role: m.role, content: m.content }));
      const res = await sendChat(userMsg, history);
      setMessages(prev => [...prev, { role: 'assistant', content: res.reply, source: res.source, suggestions: res.suggestions }]);
    } catch {
      setMessages(prev => [...prev, { role: 'assistant', content: '抱歉，服务繁忙，请稍后重试或致电400-xxx-xxxx。' }]);
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className={`flex flex-col ${fullPage ? 'h-[70vh]' : 'h-[400px]'}`}>
      <div className="flex-1 overflow-y-auto p-4 space-y-3">
        {messages.map((msg, i) => (
          <div key={i}>
            <div className={`flex ${msg.role === 'user' ? 'justify-end' : 'justify-start'}`}>
              <div className={`max-w-[80%] px-4 py-2.5 rounded-2xl text-sm leading-relaxed whitespace-pre-wrap ${
                msg.role === 'user'
                  ? 'bg-primary text-white rounded-br-md'
                  : 'bg-gray-100 text-gray-800 rounded-bl-md'
              }`}>
                {msg.content}
                {msg.source === 'faq' && (
                  <div className="text-xs text-gray-400 mt-1">📚 来自知识库</div>
                )}
              </div>
            </div>
            {msg.suggestions && i === messages.length - 1 && !loading && (
              <div className="flex flex-wrap gap-2 mt-2 ml-2">
                {msg.suggestions.map((q, j) => (
                  <button
                    key={j}
                    onClick={() => { setInput(q); handleSend(); }}
                    className="text-xs bg-white border px-3 py-1.5 rounded-full hover:bg-gray-50 transition-colors text-gray-600"
                  >
                    {q}
                  </button>
                ))}
              </div>
            )}
          </div>
        ))}
        {loading && (
          <div className="flex justify-start">
            <div className="bg-gray-100 px-4 py-3 rounded-2xl rounded-bl-md">
              <div className="flex gap-1">
                <span className="w-2 h-2 bg-gray-400 rounded-full animate-bounce" style={{ animationDelay: '0s' }}></span>
                <span className="w-2 h-2 bg-gray-400 rounded-full animate-bounce" style={{ animationDelay: '0.2s' }}></span>
                <span className="w-2 h-2 bg-gray-400 rounded-full animate-bounce" style={{ animationDelay: '0.4s' }}></span>
              </div>
            </div>
          </div>
        )}
        <div ref={bottomRef} />
      </div>

      <form onSubmit={handleSend} className="border-t p-3 flex gap-2">
        <input
          type="text"
          value={input}
          onChange={e => setInput(e.target.value)}
          placeholder="输入您的问题..."
          className="flex-1 border rounded-full px-4 py-2 text-sm outline-none focus:border-primary"
          maxLength={500}
          disabled={loading}
        />
        <button
          type="submit"
          disabled={loading || !input.trim()}
          className="bg-primary text-white w-10 h-10 rounded-full flex items-center justify-center hover:bg-primary-dark transition-colors disabled:opacity-50 flex-shrink-0"
        >
          <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 19l9 2-9-18-9 18 9-2zm0 0v-8" />
          </svg>
        </button>
      </form>
    </div>
  );
}
