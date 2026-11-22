using Cpp2IlInjected;
using UnityEngine;

namespace Coatsink.UnityServices;

[Cpp2IlInjected.Token(Token = "0x2000432")]
[CreateAssetMenu(fileName = "UnityServicesEnvironmentSettings", menuName = "ScriptableObjects/Unity Service Environment Override")]
public class UnityServicesEnvironmentSettings : ScriptableObject
{
	[Cpp2IlInjected.Token(Token = "0x2000433")]
	public enum ServiceEnvironmentType
	{
		[Cpp2IlInjected.Token(Token = "0x400169F")]
		production,
		[Cpp2IlInjected.Token(Token = "0x40016A0")]
		development,
		[Cpp2IlInjected.Token(Token = "0x40016A1")]
		staging
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400169C")]
	[Tooltip("Use the supplied override?")]
	public bool ShouldUseOverride;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x400169D")]
	[Tooltip("Specify a service environment to use instead of development for PIE and dev builds, production for everything else")]
	public ServiceEnvironmentType OverrideSetting;

	[Cpp2IlInjected.Token(Token = "0x6001775")]
	[Cpp2IlInjected.Address(RVA = "0x3E2700", Offset = "0x3E1700", VA = "0x1803E2700")]
	public UnityServicesEnvironmentSettings()
	{
	}
}
