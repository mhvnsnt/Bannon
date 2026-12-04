using Cinemachine;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.DebugTools.Localisation;

[Cpp2IlInjected.Token(Token = "0x200080A")]
public class LocalisationCameraTracker : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40028E4")]
	private CinemachineVirtualCamera m_camera;

	[Cpp2IlInjected.Token(Token = "0x1700050E")]
	private CinemachineVirtualCamera camera
	{
		[Cpp2IlInjected.Token(Token = "0x6003167")]
		[Cpp2IlInjected.Address(RVA = "0x6E8CF0", Offset = "0x6E7CF0", VA = "0x1806E8CF0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6003168")]
	[Cpp2IlInjected.Address(RVA = "0x6E8D80", Offset = "0x6E7D80", VA = "0x1806E8D80")]
	private void LateUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003169")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public LocalisationCameraTracker()
	{
	}
}
