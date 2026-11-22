using System.Collections.Generic;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using Femur;
using GB.Networking.Delegates;
using UnityEngine;
using UnityEngine.Networking;

namespace GB.NetworkedInput;

[Cpp2IlInjected.Token(Token = "0x20005A0")]
public class InputState : NetworkBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x4001D2B")]
	public const float MIN_MOVEMENT_DELTA = 0.001f;

	[Cpp2IlInjected.Token(Token = "0x4001D2C")]
	public const string INPUT_JUMP = "Jump";

	[Cpp2IlInjected.Token(Token = "0x4001D2D")]
	public const string INPUT_JUMP_DOUBLE = "DoubleJump";

	[Cpp2IlInjected.Token(Token = "0x4001D2E")]
	public const string INPUT_DUCK = "Duck";

	[Cpp2IlInjected.Token(Token = "0x4001D2F")]
	public const string INPUT_LIFT = "Lift";

	[Cpp2IlInjected.Token(Token = "0x4001D30")]
	public const string INPUT_KICK = "Kick";

	[Cpp2IlInjected.Token(Token = "0x4001D31")]
	public const string INPUT_GRAB_LEFT = "LeftGrab";

	[Cpp2IlInjected.Token(Token = "0x4001D32")]
	public const string INPUT_GRAB_RIGHT = "RightGrab";

	[Cpp2IlInjected.Token(Token = "0x4001D33")]
	public const string INPUT_HORIZONTAL_MOVEMENT = "HoriMove";

	[Cpp2IlInjected.Token(Token = "0x4001D34")]
	public const string INPUT_VERTICAL_MOVEMENT = "VertMove";

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001D35")]
	private Dictionary<string, DigitalState> DigitalInputState;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001D36")]
	private Dictionary<string, float> AnalogueInputState;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4001D39")]
	private Actor _Actor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4001D3A")]
	private InputDriver _Driver;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4001D3B")]
	private bool _LockInput;

	[Cpp2IlInjected.Token(Token = "0x4001D3C")]
	private static int kRpcRpc_RescanInput;

	[Cpp2IlInjected.Token(Token = "0x4001D3D")]
	private static int kRpcRpc_SetVibration;

	[Cpp2IlInjected.Token(Token = "0x4001D3E")]
	private static int kCmdCmdAlterDigitalInput;

	[Cpp2IlInjected.Token(Token = "0x4001D3F")]
	private static int kCmdCmdAlterAnalogueInput;

	[Cpp2IlInjected.Token(Token = "0x1700031D")]
	public float TimeSinceLastInput
	{
		[Cpp2IlInjected.Token(Token = "0x6002186")]
		[Cpp2IlInjected.Address(RVA = "0x5A3300", Offset = "0x5A2300", VA = "0x1805A3300")]
		[CompilerGenerated]
		get
		{
			return default(float);
		}
		[Cpp2IlInjected.Token(Token = "0x6002187")]
		[Cpp2IlInjected.Address(RVA = "0x5A3310", Offset = "0x5A2310", VA = "0x1805A3310")]
		[CompilerGenerated]
		private set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000068")]
	public static event Handler OnLocalPlayerSpawned
	{
		[Cpp2IlInjected.Token(Token = "0x6002183")]
		[Cpp2IlInjected.Address(RVA = "0x5A30C0", Offset = "0x5A20C0", VA = "0x1805A30C0")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6002184")]
		[Cpp2IlInjected.Address(RVA = "0x5A31B0", Offset = "0x5A21B0", VA = "0x1805A31B0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002185")]
	[Cpp2IlInjected.Address(RVA = "0x5A32A0", Offset = "0x5A22A0", VA = "0x1805A32A0")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002188")]
	[Cpp2IlInjected.Address(RVA = "0x5A3320", Offset = "0x5A2320", VA = "0x1805A3320")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002189")]
	[Cpp2IlInjected.Address(RVA = "0x5A3330", Offset = "0x5A2330", VA = "0x1805A3330")]
	private void RegenInputDictionaries()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600218A")]
	[Cpp2IlInjected.Address(RVA = "0x5A3780", Offset = "0x5A2780", VA = "0x1805A3780")]
	public void Initialise()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600218B")]
	[Cpp2IlInjected.Address(RVA = "0x5A39F0", Offset = "0x5A29F0", VA = "0x1805A39F0")]
	public void FlushTimeSinceLastInput()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600218C")]
	[Cpp2IlInjected.Address(RVA = "0x5A3A00", Offset = "0x5A2A00", VA = "0x1805A3A00")]
	[Server]
	public void LockInput()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600218D")]
	[Cpp2IlInjected.Address(RVA = "0x5A3AD0", Offset = "0x5A2AD0", VA = "0x1805A3AD0")]
	[Server]
	public void UnlockInput()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600218E")]
	[Cpp2IlInjected.Address(RVA = "0x5A3BB0", Offset = "0x5A2BB0", VA = "0x1805A3BB0")]
	[ClientRpc]
	private void Rpc_RescanInput()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600218F")]
	[Cpp2IlInjected.Address(RVA = "0x5A3CB0", Offset = "0x5A2CB0", VA = "0x1805A3CB0")]
	[ClientRpc]
	private void Rpc_SetVibration(float lowFrequency, float highFrequency, float duration)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002190")]
	[Cpp2IlInjected.Address(RVA = "0x5A3DF0", Offset = "0x5A2DF0", VA = "0x1805A3DF0")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002191")]
	[Cpp2IlInjected.Address(RVA = "0x5A3E60", Offset = "0x5A2E60", VA = "0x1805A3E60")]
	public void FixedUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002192")]
	[Cpp2IlInjected.Address(RVA = "0x5A3F50", Offset = "0x5A2F50", VA = "0x1805A3F50")]
	public bool GetDigitalInput(string input)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002193")]
	[Cpp2IlInjected.Address(RVA = "0x5A3FB0", Offset = "0x5A2FB0", VA = "0x1805A3FB0")]
	public bool GetDigitalInputJustDown(string input)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002194")]
	[Cpp2IlInjected.Address(RVA = "0x5A4030", Offset = "0x5A3030", VA = "0x1805A4030")]
	public bool GetDigitalInputJustUp(string input)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002195")]
	[Cpp2IlInjected.Address(RVA = "0x5A40B0", Offset = "0x5A30B0", VA = "0x1805A40B0")]
	public float GetAnalogueInput(string input)
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x6002196")]
	[Cpp2IlInjected.Address(RVA = "0x5A41A0", Offset = "0x5A31A0", VA = "0x1805A41A0")]
	public bool GetAnyInputDown()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002197")]
	[Cpp2IlInjected.Address(RVA = "0x5A4350", Offset = "0x5A3350", VA = "0x1805A4350")]
	public void FlushSetDigitalInput(string input, bool value, bool forceOverride = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002198")]
	[Cpp2IlInjected.Address(RVA = "0x5A44A0", Offset = "0x5A34A0", VA = "0x1805A44A0")]
	public void SetDigitalInput(string input, bool value, bool forceOverride = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002199")]
	[Cpp2IlInjected.Address(RVA = "0x5A4620", Offset = "0x5A3620", VA = "0x1805A4620")]
	public void SetAnalogueInput(string input, float value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600219A")]
	[Cpp2IlInjected.Address(RVA = "0x5A4820", Offset = "0x5A3820", VA = "0x1805A4820")]
	private bool SignificantChange(float o, float n)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600219B")]
	[Cpp2IlInjected.Address(RVA = "0x5A4850", Offset = "0x5A3850", VA = "0x1805A4850")]
	[Command]
	private void CmdAlterDigitalInput(string input, bool value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600219C")]
	[Cpp2IlInjected.Address(RVA = "0x5A4870", Offset = "0x5A3870", VA = "0x1805A4870")]
	[Command]
	private void CmdAlterAnalogueInput(string input, float value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600219D")]
	[Cpp2IlInjected.Address(RVA = "0x5A4880", Offset = "0x5A3880", VA = "0x1805A4880")]
	public void FlushCurrentInputs()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600219E")]
	[Cpp2IlInjected.Address(RVA = "0x5A4890", Offset = "0x5A3890", VA = "0x1805A4890")]
	public void SetVibration(float lowFrequency, float highFrequency, float duration)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600219F")]
	[Cpp2IlInjected.Address(RVA = "0x5A4A30", Offset = "0x5A3A30", VA = "0x1805A4A30")]
	public void StopVibration()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60021A0")]
	[Cpp2IlInjected.Address(RVA = "0x5A4B90", Offset = "0x5A3B90", VA = "0x1805A4B90")]
	public InputState()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60021A1")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void UNetVersion()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60021A2")]
	[Cpp2IlInjected.Address(RVA = "0x5A4C00", Offset = "0x5A3C00", VA = "0x1805A4C00")]
	protected static void InvokeCmdCmdAlterDigitalInput(NetworkBehaviour obj, NetworkReader reader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60021A3")]
	[Cpp2IlInjected.Address(RVA = "0x5A4D80", Offset = "0x5A3D80", VA = "0x1805A4D80")]
	protected static void InvokeCmdCmdAlterAnalogueInput(NetworkBehaviour obj, NetworkReader reader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60021A4")]
	[Cpp2IlInjected.Address(RVA = "0x5A4EF0", Offset = "0x5A3EF0", VA = "0x1805A4EF0")]
	public void CallCmdAlterDigitalInput(string input, bool value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60021A5")]
	[Cpp2IlInjected.Address(RVA = "0x5A5160", Offset = "0x5A4160", VA = "0x1805A5160")]
	public void CallCmdAlterAnalogueInput(string input, float value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60021A6")]
	[Cpp2IlInjected.Address(RVA = "0x5A53C0", Offset = "0x5A43C0", VA = "0x1805A53C0")]
	protected static void InvokeRpcRpc_RescanInput(NetworkBehaviour obj, NetworkReader reader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60021A7")]
	[Cpp2IlInjected.Address(RVA = "0x5A55D0", Offset = "0x5A45D0", VA = "0x1805A55D0")]
	protected static void InvokeRpcRpc_SetVibration(NetworkBehaviour obj, NetworkReader reader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60021A8")]
	[Cpp2IlInjected.Address(RVA = "0x5A5830", Offset = "0x5A4830", VA = "0x1805A5830")]
	public void CallRpc_RescanInput()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60021A9")]
	[Cpp2IlInjected.Address(RVA = "0x5A5A50", Offset = "0x5A4A50", VA = "0x1805A5A50")]
	public void CallRpc_SetVibration(float lowFrequency, float highFrequency, float duration)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60021AA")]
	[Cpp2IlInjected.Address(RVA = "0x5A5CC0", Offset = "0x5A4CC0", VA = "0x1805A5CC0")]
	static InputState()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60021AB")]
	[Cpp2IlInjected.Address(RVA = "0x4672A0", Offset = "0x4662A0", VA = "0x1804672A0", Slot = "8")]
	public override bool OnSerialize(NetworkWriter writer, bool forceAll)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60021AC")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "9")]
	public override void OnDeserialize(NetworkReader reader, bool initialState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60021AD")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "10")]
	public override void PreStartClient()
	{
	}
}
