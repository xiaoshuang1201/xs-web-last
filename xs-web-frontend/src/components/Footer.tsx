export default function Footer() {
  return (
    <footer className="bg-surface-dark text-gray-500 mt-auto">
      <div className="max-w-[1800px] mx-auto px-6 lg:px-12 py-16">
        <div className="grid grid-cols-1 md:grid-cols-3 gap-12">
          <div>
            <div className="flex items-center gap-3 mb-4">
              <span className="w-10 h-10 rounded-xl bg-primary/20 flex items-center justify-center text-primary font-bold text-base">新</span>
              <span className="text-white font-bold text-lg">新鼎电炉科技</span>
            </div>
            <p className="text-sm leading-relaxed text-gray-500">
              专注 IGBT 中频炉研发制造<br />
              为客户提供高效节能的感应加热解决方案
            </p>
          </div>

          <div>
            <h4 className="text-white font-semibold text-sm mb-5 tracking-wide">快速链接</h4>
            <div className="space-y-3 text-sm">
              <a href="/products" className="block text-gray-500 hover:text-primary transition-colors">产品中心</a>
              <a href="/inquiry" className="block text-gray-500 hover:text-primary transition-colors">在线询价</a>
              <a href="/repair" className="block text-gray-500 hover:text-primary transition-colors">售后报修</a>
              <a href="/customer-service" className="block text-gray-500 hover:text-primary transition-colors">智能客服</a>
            </div>
          </div>

          <div>
            <h4 className="text-white font-semibold text-sm mb-5 tracking-wide">联系我们</h4>
            <div className="space-y-3 text-sm text-gray-500">
              <p>400-xxx-xxxx</p>
              <p>contact@xdinglu.com</p>
              <p>公司地址（待填写）</p>
            </div>
          </div>
        </div>

        <div className="border-t border-white/5 mt-14 pt-8 text-center text-xs text-gray-600">
          <p>&copy; {new Date().getFullYear()} 新鼎电炉科技有限公司 All rights reserved.</p>
          <p className="mt-1">ICP 备案号：待申请</p>
        </div>
      </div>
    </footer>
  );
}
