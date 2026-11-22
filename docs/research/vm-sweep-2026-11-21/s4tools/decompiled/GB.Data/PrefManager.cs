using System;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Data;

[Cpp2IlInjected.Token(Token = "0x20006A9")]
public static class PrefManager
{
	[Cpp2IlInjected.Token(Token = "0x4002212")]
	private static int TARGET_VERSION;

	[Cpp2IlInjected.Token(Token = "0x4002213")]
	public static string SAVE_FILE;

	[Cpp2IlInjected.Token(Token = "0x4002215")]
	private static JSONObject _prefs;

	[Cpp2IlInjected.Token(Token = "0x4002216")]
	private static bool _dirty;

	[Cpp2IlInjected.Token(Token = "0x170003F8")]
	public static bool Initialised
	{
		[Cpp2IlInjected.Token(Token = "0x60027FC")]
		[Cpp2IlInjected.Address(RVA = "0x613490", Offset = "0x612490", VA = "0x180613490")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170003F9")]
	public static bool Dirty
	{
		[Cpp2IlInjected.Token(Token = "0x60027FD")]
		[Cpp2IlInjected.Address(RVA = "0x6134F0", Offset = "0x6124F0", VA = "0x1806134F0")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000077")]
	public static event Action OnLoadComplete
	{
		[Cpp2IlInjected.Token(Token = "0x60027FA")]
		[Cpp2IlInjected.Address(RVA = "0x6132B0", Offset = "0x6122B0", VA = "0x1806132B0")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x60027FB")]
		[Cpp2IlInjected.Address(RVA = "0x6133A0", Offset = "0x6123A0", VA = "0x1806133A0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60027F9")]
	[Cpp2IlInjected.Address(RVA = "0x613230", Offset = "0x612230", VA = "0x180613230")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60027FE")]
	[Cpp2IlInjected.Address(RVA = "0x613540", Offset = "0x612540", VA = "0x180613540")]
	public static void LoadData()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60027FF")]
	[Cpp2IlInjected.Address(RVA = "0x613850", Offset = "0x612850", VA = "0x180613850")]
	public static void SaveData()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002800")]
	[Cpp2IlInjected.Address(RVA = "0x6139A0", Offset = "0x6129A0", VA = "0x1806139A0")]
	private static JSONObject GetLevel(string tag, bool create = false)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002801")]
	[Cpp2IlInjected.Address(RVA = "0x613BC0", Offset = "0x612BC0", VA = "0x180613BC0")]
	public static bool HasKey(string tag)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002802")]
	[Cpp2IlInjected.Address(RVA = "0x613C30", Offset = "0x612C30", VA = "0x180613C30")]
	public static void ClearData()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002803")]
	[Cpp2IlInjected.Address(RVA = "0x613D60", Offset = "0x612D60", VA = "0x180613D60")]
	public static bool Write(string tag, bool value)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002804")]
	[Cpp2IlInjected.Address(RVA = "0x613E80", Offset = "0x612E80", VA = "0x180613E80")]
	public static bool Write(string tag, int value)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002805")]
	[Cpp2IlInjected.Address(RVA = "0x613FA0", Offset = "0x612FA0", VA = "0x180613FA0")]
	public static bool Write(string tag, float value)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002806")]
	[Cpp2IlInjected.Address(RVA = "0x6140C0", Offset = "0x6130C0", VA = "0x1806140C0")]
	public static bool Write(string tag, string value)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002807")]
	[Cpp2IlInjected.Address(RVA = "0x614230", Offset = "0x613230", VA = "0x180614230")]
	public static bool Write(string tag, JSONObject value)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002808")]
	[Cpp2IlInjected.Address(RVA = "0x614300", Offset = "0x613300", VA = "0x180614300")]
	public static bool Read(string tag, bool fallback)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002809")]
	[Cpp2IlInjected.Address(RVA = "0x614420", Offset = "0x613420", VA = "0x180614420")]
	public static int Read(string tag, int fallback)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x600280A")]
	[Cpp2IlInjected.Address(RVA = "0x6144B0", Offset = "0x6134B0", VA = "0x1806144B0")]
	public static float Read(string tag, float fallback)
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x600280B")]
	[Cpp2IlInjected.Address(RVA = "0x614550", Offset = "0x613550", VA = "0x180614550")]
	public static string Read(string tag, string fallback)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600280C")]
	[Cpp2IlInjected.Address(RVA = "0x614630", Offset = "0x613630", VA = "0x180614630")]
	public static JSONObject Read(string tag)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600280D")]
	[Cpp2IlInjected.Address(RVA = "0x6146A0", Offset = "0x6136A0", VA = "0x1806146A0")]
	public static void DeleteKey(string tag)
	{
	}
}
