using System;
using System.Diagnostics;
using System.IO;
class Launcher {
    static int Main() {
        string root = AppDomain.CurrentDomain.BaseDirectory;
        string script = Path.Combine(root, ".devcontainer", "start-windows.ps1");
        if (!File.Exists(script)) { Console.WriteLine("Extraire tout le dossier avant de lancer DEMARRER.exe."); Console.ReadLine(); return 1; }
        try {
            var info = new ProcessStartInfo("powershell.exe", "-NoProfile -ExecutionPolicy Bypass -File \"" + script + "\"");
            info.WorkingDirectory = root;
            info.UseShellExecute = false;
            var process = Process.Start(info);
            process.WaitForExit();
            if (process.ExitCode != 0) { Console.WriteLine("Appuyer sur Entree pour fermer."); Console.ReadLine(); }
            return process.ExitCode;
        } catch (Exception error) { Console.WriteLine(error.Message); Console.ReadLine(); return 1; }
    }
}
