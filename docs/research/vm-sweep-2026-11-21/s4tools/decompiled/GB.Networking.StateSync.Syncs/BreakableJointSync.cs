using System.Runtime.CompilerServices;
using CoreNet.StateSync.Syncs;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Networking.StateSync.Syncs;

[Cpp2IlInjected.Token(Token = "0x2000891")]
public class BreakableJointSync : RigidbodySync
{
	[Cpp2IlInjected.Token(Token = "0x2000892")]
	public struct JointInvulnerables
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4002A64")]
		public float cachedForce;

		[Cpp2IlInjected.FieldOffset(Offset = "0x4")]
		[Cpp2IlInjected.Token(Token = "0x4002A65")]
		public float cachedTorque;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x4002A66")]
		public Joint cachedJoints;
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x4002A5E")]
	[Tooltip("This should be the name of the gameobject under Actor/Colliders")]
	public string ParentTransformName;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x4002A5F")]
	private JointBreakEvent _jointBreakEvent;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA0")]
	[Cpp2IlInjected.Token(Token = "0x4002A60")]
	public bool OverrideAutoKinematic;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA8")]
	[Cpp2IlInjected.Token(Token = "0x4002A61")]
	private Joint _clientJointCache;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB8")]
	[Cpp2IlInjected.Token(Token = "0x4002A63")]
	private JointInvulnerables[] invulnerableJoints;

	[Cpp2IlInjected.Token(Token = "0x17000538")]
	private bool Invulnerable
	{
		[Cpp2IlInjected.Token(Token = "0x600344B")]
		[Cpp2IlInjected.Address(RVA = "0x7178B0", Offset = "0x7168B0", VA = "0x1807178B0")]
		[CompilerGenerated]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x600344A")]
		[Cpp2IlInjected.Address(RVA = "0x7178A0", Offset = "0x7168A0", VA = "0x1807178A0")]
		[CompilerGenerated]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600344C")]
	[Cpp2IlInjected.Address(RVA = "0x7178C0", Offset = "0x7168C0", VA = "0x1807178C0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600344D")]
	[Cpp2IlInjected.Address(RVA = "0x717E20", Offset = "0x716E20", VA = "0x180717E20")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600344E")]
	[Cpp2IlInjected.Address(RVA = "0x5CE220", Offset = "0x5CD220", VA = "0x1805CE220")]
	public JointInvulnerables[] GetJoints()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600344F")]
	[Cpp2IlInjected.Address(RVA = "0x717FF0", Offset = "0x716FF0", VA = "0x180717FF0")]
	private void GameStarted()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003450")]
	[Cpp2IlInjected.Address(RVA = "0x718220", Offset = "0x717220", VA = "0x180718220", Slot = "4")]
	public override void SetSyncing(bool syncing, bool isServer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003451")]
	[Cpp2IlInjected.Address(RVA = "0x7183A0", Offset = "0x7173A0", VA = "0x1807183A0")]
	private void SetupBreakableJoint(bool syncing)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003452")]
	[Cpp2IlInjected.Address(RVA = "0x3E98E0", Offset = "0x3E88E0", VA = "0x1803E98E0")]
	public BreakableJointSync()
	{
	}
}
