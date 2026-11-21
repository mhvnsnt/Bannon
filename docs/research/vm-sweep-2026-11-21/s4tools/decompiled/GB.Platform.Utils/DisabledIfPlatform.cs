using Cpp2IlInjected;
using UnityEngine;

namespace GB.Platform.Utils;

[Cpp2IlInjected.Token(Token = "0x200055A")]
public class DisabledIfPlatform : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001BCF")]
	[SerializeField]
	public bool OnNone;

	[Cpp2IlInjected.FieldOffset(Offset = "0x19")]
	[Cpp2IlInjected.Token(Token = "0x4001BD0")]
	[SerializeField]
	public bool OnSteam;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1A")]
	[Cpp2IlInjected.Token(Token = "0x4001BD1")]
	[SerializeField]
	public bool OnPS4VR;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1B")]
	[Cpp2IlInjected.Token(Token = "0x4001BD2")]
	[SerializeField]
	public bool OnPS4NoneVR;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4001BD3")]
	[SerializeField]
	public bool OnOculusVR;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1D")]
	[Cpp2IlInjected.Token(Token = "0x4001BD4")]
	[SerializeField]
	public bool OnOculusNoneVR;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1E")]
	[Cpp2IlInjected.Token(Token = "0x4001BD5")]
	[SerializeField]
	public bool OnXboxOne;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1F")]
	[Cpp2IlInjected.Token(Token = "0x4001BD6")]
	[SerializeField]
	public bool OnSwitch;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001BD7")]
	[SerializeField]
	public PlatformOverride OnEditorOverride;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4001BD8")]
	[SerializeField]
	public PlatformOverride OnOverride;

	[Cpp2IlInjected.Token(Token = "0x6001EE8")]
	[Cpp2IlInjected.Address(RVA = "0x56CC40", Offset = "0x56BC40", VA = "0x18056CC40")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001EE9")]
	[Cpp2IlInjected.Address(RVA = "0x56CC40", Offset = "0x56BC40", VA = "0x18056CC40")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001EEA")]
	[Cpp2IlInjected.Address(RVA = "0x56CC50", Offset = "0x56BC50", VA = "0x18056CC50")]
	private void RunChecks()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001EEB")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public DisabledIfPlatform()
	{
	}
}
