using System.Runtime.CompilerServices;
using CoreNet.Model;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.DebugTools;

[Cpp2IlInjected.Token(Token = "0x20007FF")]
public class DebugManager : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x40028A8")]
	private static readonly int FPS_BUFFER_SIZE;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40028A9")]
	[SerializeField]
	[Tooltip("Debug Variables controller reference")]
	private DebugVariables _debugVariables;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40028AA")]
	private DebugVariable<string> _fpsVariable;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40028AB")]
	private DebugVariable<string> _pingVariable;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40028AC")]
	private DebugVariable<string> _memoryVariable;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40028AD")]
	private NetModel _Model;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40028AE")]
	private PostCompileInfo serverInfo;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40028AF")]
	private int[] fpsBuffer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x40028B0")]
	private int currentFrame;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x40028B1")]
	private DebugVariable<string> serverBranch;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x40028B2")]
	private DebugVariable<string> serverHash;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x40028B3")]
	private DebugVariable<string> serverBuildDate;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x40028B4")]
	private DebugVariable<string> serverNetVersion;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x40028B5")]
	private PhysicsDebugManager _physicsDebugManager;

	[Cpp2IlInjected.Token(Token = "0x170004FF")]
	public static bool ResetFPSStats
	{
		[Cpp2IlInjected.Token(Token = "0x6003110")]
		[Cpp2IlInjected.Address(RVA = "0x6E4800", Offset = "0x6E3800", VA = "0x1806E4800")]
		[CompilerGenerated]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x6003111")]
		[Cpp2IlInjected.Address(RVA = "0x6E4850", Offset = "0x6E3850", VA = "0x1806E4850")]
		[CompilerGenerated]
		internal set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6003112")]
	[Cpp2IlInjected.Address(RVA = "0x6E48B0", Offset = "0x6E38B0", VA = "0x1806E48B0")]
	public void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003113")]
	[Cpp2IlInjected.Address(RVA = "0x6E4A80", Offset = "0x6E3A80", VA = "0x1806E4A80")]
	private void OnNetRoundOrganiserStarted()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003114")]
	[Cpp2IlInjected.Address(RVA = "0x6E4C00", Offset = "0x6E3C00", VA = "0x1806E4C00")]
	private void OnRoundStart()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003115")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void OnServerInfoSet(PostCompileInfo item)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003116")]
	[Cpp2IlInjected.Address(RVA = "0x6E4D30", Offset = "0x6E3D30", VA = "0x1806E4D30")]
	private void ShowVersionInfo()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003117")]
	[Cpp2IlInjected.Address(RVA = "0x6E4F80", Offset = "0x6E3F80", VA = "0x1806E4F80")]
	private void ShowPerformanceInfo()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003118")]
	[Cpp2IlInjected.Address(RVA = "0x6E50A0", Offset = "0x6E40A0", VA = "0x1806E50A0")]
	private void ShowPhysicsInfo()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003119")]
	[Cpp2IlInjected.Address(RVA = "0x6E51C0", Offset = "0x6E41C0", VA = "0x1806E51C0")]
	private void UpdatePhysicsInfo()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600311A")]
	[Cpp2IlInjected.Address(RVA = "0x6E51E0", Offset = "0x6E41E0", VA = "0x1806E51E0")]
	public DebugManager()
	{
	}
}
