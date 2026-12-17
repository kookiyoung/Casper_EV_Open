package casper.ev.open.app;

import java.net.InetAddress;
import java.net.Socket;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;

/* renamed from: casper.ev.open.app.q, reason: case insensitive filesystem */
/* loaded from: classes.dex */
final class C0064q extends SSLSocketFactory {
    static C0064q b;

    /* renamed from: a, reason: collision with root package name */
    final SSLSocketFactory f159a;

    C0064q(SSLSocketFactory sSLSocketFactory) {
        this.f159a = sSLSocketFactory;
    }

    static synchronized C0064q a() throws Exception {
        if (b == null) {
            SSLContext sSLContext = SSLContext.getInstance("TLSv1.2");
            sSLContext.init(null, null, null);
            b = new C0064q(sSLContext.getSocketFactory());
        }
        return b;
    }

    Socket b(Socket socket) {
        if (socket instanceof SSLSocket) {
            ((SSLSocket) socket).setEnabledProtocols(new String[]{"TLSv1.1", "TLSv1.2"});
        }
        return socket;
    }

    @Override // javax.net.ssl.SSLSocketFactory
    public Socket createSocket(Socket socket, String str, int i, boolean z) throws java.io.IOException {
        return b(this.f159a.createSocket(socket, str, i, z));
    }

    @Override // javax.net.ssl.SSLSocketFactory
    public String[] getDefaultCipherSuites() {
        return this.f159a.getDefaultCipherSuites();
    }

    @Override // javax.net.ssl.SSLSocketFactory
    public String[] getSupportedCipherSuites() {
        return this.f159a.getSupportedCipherSuites();
    }

    @Override // javax.net.SocketFactory
    public Socket createSocket(String str, int i) throws java.io.IOException {
        return b(this.f159a.createSocket(str, i));
    }

    @Override // javax.net.SocketFactory
    public Socket createSocket(String str, int i, InetAddress inetAddress, int i2) throws java.io.IOException {
        return b(this.f159a.createSocket(str, i, inetAddress, i2));
    }

    @Override // javax.net.SocketFactory
    public Socket createSocket(InetAddress inetAddress, int i) throws java.io.IOException {
        return b(this.f159a.createSocket(inetAddress, i));
    }

    @Override // javax.net.SocketFactory
    public Socket createSocket(InetAddress inetAddress, int i, InetAddress inetAddress2, int i2) throws java.io.IOException {
        return b(this.f159a.createSocket(inetAddress, i, inetAddress2, i2));
    }
}
