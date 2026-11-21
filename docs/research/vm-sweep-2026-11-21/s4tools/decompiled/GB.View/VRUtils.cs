using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine.XR;

namespace GB.View;

[Cpp2IlInjected.Token(Token = "0x200075E")]
public static class VRUtils
{
	[Cpp2IlInjected.Token(Token = "0x40025CC")]
	private static bool _vrChecked;

	[Cpp2IlInjected.Token(Token = "0x40025CD")]
	private static bool _vrResult;

	[Cpp2IlInjected.Token(Token = "0x40025CE")]
	public const float TRACKING_MULTIPLIER = 2f;

	[Cpp2IlInjected.Token(Token = "0x40025CF")]
	public const string VRNameOculus = "Oculus";

	[Cpp2IlInjected.Token(Token = "0x40025D0")]
	public const string VRNamePSVR = "PSVR";

	[Cpp2IlInjected.Token(Token = "0x40025D1")]
	public const string VRModelRiftS = "rift s";

	[Cpp2IlInjected.Token(Token = "0x40025D2")]
	private static List<InputDevice> _devices;

	[Cpp2IlInjected.Token(Token = "0x6002D05")]
	[Cpp2IlInjected.Address(RVA = "0x675580", Offset = "0x674580", VA = "0x180675580")]
	public static void ConvertAllCanvases()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D06")]
	[Cpp2IlInjected.Address(RVA = "0x6757C0", Offset = "0x6747C0", VA = "0x1806757C0")]
	public static bool IsVR()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002D07")]
	[Cpp2IlInjected.Address(RVA = "0x675970", Offset = "0x674970", VA = "0x180675970")]
	private static bool CheckVR()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002D08")]
	[Cpp2IlInjected.Address(RVA = "0x675AE0", Offset = "0x674AE0", VA = "0x180675AE0")]
	public static string GetVRDeviceType()
	{
		return null;
	}
}
