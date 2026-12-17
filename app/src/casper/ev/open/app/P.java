package casper.ev.open.app;

/* loaded from: classes.dex */
class P implements Runnable {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ boolean f59a;
    final /* synthetic */ Q b;

    P(Q q, boolean z) {
        this.b = q;
        this.f59a = z;
    }

    @Override // java.lang.Runnable
    public void run() {
        if (!this.f59a) {
            this.b.b.J0("저장했습니다. 차량 모드가 아직 준비되지 않아 Gen5W 헤드유닛을 재부팅한 뒤 연결부터 적용됩니다.", StatusActivity.L0);
            return;
        }
        StatusActivity statusActivity = this.b.b;
        StringBuilder sb = new StringBuilder();
        sb.append(this.b.f63a ? "전체 화면으로" : "분할 화면 버튼이 나오게");
        sb.append(" 바꿨습니다. 무선 CarPlay·Android Auto는 잠깐 다시 연결되며 바로 적용됩니다(유선은 다음 연결부터).");
        statusActivity.J0(sb.toString(), StatusActivity.L0);
    }
}
