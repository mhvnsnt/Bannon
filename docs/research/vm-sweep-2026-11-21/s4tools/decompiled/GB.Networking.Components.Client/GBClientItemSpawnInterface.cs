using CoreNet.Components;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Networking.Components.Client;

[Cpp2IlInjected.Token(Token = "0x2000870")]
public class GBClientItemSpawnInterface : NetComponent
{
	[Cpp2IlInjected.Token(Token = "0x4002A1C")]
	private const float SPAWN_REQUEST_COOLDOWN = 1f;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002A1D")]
	private float _currentRequestCooldown;

	[Cpp2IlInjected.Token(Token = "0x6003358")]
	[Cpp2IlInjected.Address(RVA = "0x703890", Offset = "0x702890", VA = "0x180703890")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003359")]
	[Cpp2IlInjected.Address(RVA = "0x703EA0", Offset = "0x702EA0", VA = "0x180703EA0")]
	private void RequestObjectSpawn(int objectID, Vector3 offset, bool rotate)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600335A")]
	[Cpp2IlInjected.Address(RVA = "0x703FC0", Offset = "0x702FC0", VA = "0x180703FC0")]
	private void RequestAIActorSpawn(int objectID, Vector3 offset)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600335B")]
	[Cpp2IlInjected.Address(RVA = "0x7040D0", Offset = "0x7030D0", VA = "0x1807040D0")]
	private Vector3 GetCursorWorldPosition()
	{
		return default(Vector3);
	}

	[Cpp2IlInjected.Token(Token = "0x600335C")]
	[Cpp2IlInjected.Address(RVA = "0x3D9700", Offset = "0x3D8700", VA = "0x1803D9700")]
	public GBClientItemSpawnInterface()
	{
	}
}
