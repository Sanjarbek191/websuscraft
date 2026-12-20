using System;
using System.Diagnostics;
using System.Drawing;
using System.IO;
using System.IO.Compression;
using System.Reflection;
using System.Text;
using System.Threading;
using System.Windows.Forms;

// WebsusCraft installer: unpacks the payload that is appended to this exe into
// %LOCALAPPDATA%\Programs\WebsusCraft and starts the game.
static class Installer
{
    const string AppName = "WebsusCraft";
    // Footer at the very end of the file: 16 marker bytes, then an 8 byte offset.
    static readonly byte[] FooterMagic = Encoding.ASCII.GetBytes("WSC-PAYLOAD-0033");
    const int FooterSize = 24;

    [STAThread]
    static void Main(string[] args)
    {
        if (args.Length > 0 && args[0].Equals("/S", StringComparison.OrdinalIgnoreCase))
        {
            // Silent install, used by tests and by scripted installs.
            string log = Path.Combine(Path.GetTempPath(), "wsc-install.log");
            try
            {
                Install(new Progress<string>(delegate(string s) { }));
                File.WriteAllText(log, "ok\n");
            }
            catch (Exception ex)
            {
                File.WriteAllText(log, "fail: " + ex + "\n");
                Environment.ExitCode = 1;
            }
            return;
        }
        Application.EnableVisualStyles();
        Application.SetCompatibleTextRenderingDefault(false);
        Application.Run(new SetupForm());
    }

    static string TargetDir()
    {
        string local = Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData);
        return Path.Combine(local, Path.Combine("Programs", AppName));
    }

    static long PayloadOffset(out long length)
    {
        string self = Assembly.GetExecutingAssembly().Location;
        length = 0;
        using (FileStream fs = File.OpenRead(self))
        {
            if (fs.Length < FooterSize + 1000) return -1;
            fs.Seek(-FooterSize, SeekOrigin.End);
            byte[] foot = new byte[FooterSize];
            if (fs.Read(foot, 0, FooterSize) != FooterSize) return -1;
            for (int i = 0; i < FooterMagic.Length; i++)
            {
                if (foot[i] != FooterMagic[i]) return -1;
            }
            long off = BitConverter.ToInt64(foot, 16);
            length = fs.Length - FooterSize - off;
            if (off <= 0 || length < 1000) return -1;
            return off;
        }
    }

    static void Install(IProgress<string> report)
    {
        string self = Assembly.GetExecutingAssembly().Location;
        long len;
        long off = PayloadOffset(out len);
        if (off < 0 || len < 1000) throw new Exception("O'rnatish fayli shikastlangan (payload topilmadi).");
        report.Report("O'rnatilmoqda...");
        string tmp = Path.Combine(Path.GetTempPath(), "websuscraft-payload-" + Guid.NewGuid().ToString("N") + ".zip");
        using (FileStream src = File.OpenRead(self))
        using (FileStream dst = File.Create(tmp))
        {
            src.Seek(off, SeekOrigin.Begin);
            byte[] buf = new byte[1 << 20];
            long left = len;
            while (left > 0)
            {
                int n = src.Read(buf, 0, (int)Math.Min(buf.Length, left));
                if (n <= 0) break;
                dst.Write(buf, 0, n);
                left -= n;
            }
        }
        string target = TargetDir();
        try
        {
            if (Directory.Exists(target))
            {
                foreach (string f in Directory.GetFiles(target, "*", SearchOption.AllDirectories))
                {
                    try { File.SetAttributes(f, FileAttributes.Normal); } catch { }
                }
                Directory.Delete(target, true);
            }
            Directory.CreateDirectory(target);
            report.Report("Fayllar ochilmoqda...");
            ZipFile.ExtractToDirectory(tmp, target);
        }
        finally
        {
            try { File.Delete(tmp); } catch { }
        }
        string exe = Path.Combine(target, AppName + ".exe");
        if (!File.Exists(exe)) throw new Exception("Launcher topilmadi: " + exe);
        string java = Path.Combine(target, Path.Combine("game", Path.Combine("jre", Path.Combine("bin", "javaw.exe"))));
        if (!File.Exists(java)) throw new Exception("Java topilmadi: " + java);
        report.Report("Yorliqlar yaratilmoqda...");
        MakeShortcut(Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.DesktopDirectory), AppName + ".lnk"), exe);
        string startMenu = Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.Programs), AppName);
        Directory.CreateDirectory(startMenu);
        MakeShortcut(Path.Combine(startMenu, AppName + ".lnk"), exe);
    }

    static void MakeShortcut(string path, string exe)
    {
        try
        {
            Type shellType = Type.GetTypeFromProgID("WScript.Shell");
            if (shellType == null) return;
            object shell = Activator.CreateInstance(shellType);
            object shortcut = shellType.InvokeMember("CreateShortcut", BindingFlags.InvokeMethod, null, shell, new object[] { path });
            Type sc = shortcut.GetType();
            sc.InvokeMember("TargetPath", BindingFlags.SetProperty, null, shortcut, new object[] { exe });
            sc.InvokeMember("WorkingDirectory", BindingFlags.SetProperty, null, shortcut, new object[] { Path.GetDirectoryName(exe) });
            sc.InvokeMember("IconLocation", BindingFlags.SetProperty, null, shortcut, new object[] { exe + ",0" });
            sc.InvokeMember("Save", BindingFlags.InvokeMethod, null, shortcut, null);
            System.Runtime.InteropServices.Marshal.ReleaseComObject(shortcut);
            System.Runtime.InteropServices.Marshal.ReleaseComObject(shell);
        }
        catch { }
    }

    sealed class SetupForm : Form
    {
        readonly Label status = new Label();
        readonly ProgressBar bar = new ProgressBar();
        readonly Button go = new Button();

        public SetupForm()
        {
            Text = "WebsusCraft 3.5.0 - O'rnatish";
            FormBorderStyle = FormBorderStyle.FixedDialog;
            MaximizeBox = false;
            MinimizeBox = false;
            StartPosition = FormStartPosition.CenterScreen;
            ClientSize = new Size(460, 190);
            BackColor = Color.FromArgb(32, 36, 44);
            ForeColor = Color.White;
            Font = new Font("Segoe UI", 10f);

            Label title = new Label();
            title.Text = "WebsusCraft 3.5.0";
            title.Font = new Font("Segoe UI", 16f, FontStyle.Bold);
            title.ForeColor = Color.FromArgb(140, 220, 140);
            title.SetBounds(24, 18, 400, 34);
            Controls.Add(title);

            Label info = new Label();
            info.Text = "O'yin shu papkaga o'rnatiladi:\n" + TargetDir() + "\nJava ichida, qo'shimcha dastur kerak emas.";
            info.SetBounds(24, 56, 420, 62);
            Controls.Add(info);

            status.Text = "O'rnatishga tayyor.";
            status.SetBounds(24, 122, 420, 22);
            Controls.Add(status);

            bar.SetBounds(24, 146, 300, 16);
            bar.Style = ProgressBarStyle.Marquee;
            bar.MarqueeAnimationSpeed = 0;
            Controls.Add(bar);

            go.Text = "O'rnatish";
            go.SetBounds(336, 138, 100, 32);
            go.Click += delegate { StartInstall(); };
            Controls.Add(go);
        }

        void StartInstall()
        {
            go.Enabled = false;
            bar.MarqueeAnimationSpeed = 30;
            status.Text = "O'rnatilmoqda, kuting...";
            Progress<string> progress = new Progress<string>(delegate(string s) { status.Text = s; });
            Thread t = new Thread(delegate()
            {
                try
                {
                    Install(progress);
                    BeginInvoke(new Action(delegate { Finish(true, null); }));
                }
                catch (Exception ex)
                {
                    BeginInvoke(new Action(delegate { Finish(false, ex); }));
                }
            });
            t.IsBackground = true;
            t.Start();
        }

        void Finish(bool ok, Exception ex)
        {
            bar.MarqueeAnimationSpeed = 0;
            if (!ok)
            {
                status.Text = "Xato: " + (ex == null ? "noma'lum" : ex.Message);
                go.Text = "Yopish";
                go.Enabled = true;
                go.Click += delegate { Close(); };
                return;
            }
            status.Text = "Tayyor. O'yin ochilmoqda...";
            string exe = Path.Combine(TargetDir(), AppName + ".exe");
            try { Process.Start(new ProcessStartInfo(exe) { WorkingDirectory = TargetDir() }); }
            catch (Exception e) { MessageBox.Show("O'yinni ochib bo'lmadi:\n" + e.Message); }
            Close();
        }
    }
}
