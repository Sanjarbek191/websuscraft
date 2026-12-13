using System;
using System.Diagnostics;
using System.IO;
using System.Windows.Forms;

// Starts the game with the Java runtime that ships next to this exe.
// Layout: WebsusCraft.exe, game\jre\bin\javaw.exe, game\WebsusCraft-<version>.jar
static class Launcher
{
    [STAThread]
    static void Main()
    {
        string baseDir = AppDomain.CurrentDomain.BaseDirectory;
        string gameDir = Path.Combine(baseDir, "game");
        string java = Path.Combine(gameDir, Path.Combine("jre", Path.Combine("bin", "javaw.exe")));
        string jar = FindJar(gameDir);

        if (!File.Exists(java))
        {
            MessageBox.Show("O'yin fayllari topilmadi:\n" + java + "\n\nWebsusCraft'ni qayta o'rnating.",
                "WebsusCraft", MessageBoxButtons.OK, MessageBoxIcon.Error);
            return;
        }
        if (jar == null)
        {
            MessageBox.Show("O'yin jari topilmadi: " + gameDir,
                "WebsusCraft", MessageBoxButtons.OK, MessageBoxIcon.Error);
            return;
        }

        ProcessStartInfo psi = new ProcessStartInfo(java);
        psi.Arguments = "-jar \"" + jar + "\"";
        psi.WorkingDirectory = gameDir;
        psi.UseShellExecute = false;
        psi.CreateNoWindow = true;
        try
        {
            Process.Start(psi);
        }
        catch (Exception ex)
        {
            MessageBox.Show("O'yinni ochib bo'lmadi:\n" + ex.Message,
                "WebsusCraft", MessageBoxButtons.OK, MessageBoxIcon.Error);
        }
    }

    static string FindJar(string gameDir)
    {
        if (!Directory.Exists(gameDir)) return null;
        string[] jars = Directory.GetFiles(gameDir, "WebsusCraft-*.jar");
        if (jars.Length == 0) return null;
        Array.Sort(jars, StringComparer.OrdinalIgnoreCase);
        return jars[jars.Length - 1];
    }
}
