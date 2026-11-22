using Cpp2IlInjected;
using UnityEngine;

namespace GB.View.Utils;

[Cpp2IlInjected.Token(Token = "0x200077A")]
public class DampenedChaserCamera : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400262A")]
	[SerializeField]
	private bool _vrOnly;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400262B")]
	[SerializeField]
	private Transform[] _target;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400262C")]
	private Transform _transformCache;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400262D")]
	[SerializeField]
	private Vector3 _offsetPosition;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x400262E")]
	[SerializeField]
	private float _moveSpeed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x400262F")]
	[SerializeField]
	private float _rotationSpeed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x44")]
	[Cpp2IlInjected.Token(Token = "0x4002630")]
	[SerializeField]
	private float _offsetRotation;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4002631")]
	[SerializeField]
	private float _softZoneRotation;

	[Cpp2IlInjected.Token(Token = "0x6002DAF")]
	[Cpp2IlInjected.Address(RVA = "0x681B80", Offset = "0x680B80", VA = "0x180681B80")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DB0")]
	[Cpp2IlInjected.Address(RVA = "0x681C60", Offset = "0x680C60", VA = "0x180681C60")]
	private float WantedRotation()
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x6002DB1")]
	[Cpp2IlInjected.Address(RVA = "0x681F40", Offset = "0x680F40", VA = "0x180681F40")]
	private Vector3 WantedPosition()
	{
		return default(Vector3);
	}

	[Cpp2IlInjected.Token(Token = "0x6002DB2")]
	[Cpp2IlInjected.Address(RVA = "0x682150", Offset = "0x681150", VA = "0x180682150")]
	private void LateUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DB3")]
	[Cpp2IlInjected.Address(RVA = "0x682950", Offset = "0x681950", VA = "0x180682950")]
	public DampenedChaserCamera()
	{
	}
}
