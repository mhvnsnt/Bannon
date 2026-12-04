using System.Runtime.InteropServices;
using System.Text;

[StructLayout(LayoutKind.Auto, CharSet = CharSet.Auto)]
public class CNJIOCEAADC
{
	public static string DAPLKEIBJJD(byte[] KLLPENOGFIF, byte[] APIEAPFLAIL)
	{
		for (int i = 0; i < APIEAPFLAIL.Length; i++)
		{
			APIEAPFLAIL[i] ^= KLLPENOGFIF[i % 64];
		}
		string @string = Encoding.UTF8.GetString(APIEAPFLAIL);
		return @string.Substring(0, @string.IndexOf('\ue44f'));
	}
}
