using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20001DB")]
[ExecuteInEditMode]
public class LedgeHelper : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000815")]
	[SerializeField]
	private GameObject ledgeStart;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000816")]
	[SerializeField]
	private GameObject ledgeEnd;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000817")]
	[SerializeField]
	private GameObject ledgeObject;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000818")]
	[SerializeField]
	private GameObject grabTargets;

	[Cpp2IlInjected.Token(Token = "0x60009AE")]
	[Cpp2IlInjected.Address(RVA = "0x74F6D0", Offset = "0x74E6D0", VA = "0x18074F6D0")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60009AF")]
	[Cpp2IlInjected.Address(RVA = "0x74F950", Offset = "0x74E950", VA = "0x18074F950")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60009B0")]
	[Cpp2IlInjected.Address(RVA = "0x74FB40", Offset = "0x74EB40", VA = "0x18074FB40")]
	private void SpawnObjects()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60009B1")]
	[Cpp2IlInjected.Address(RVA = "0x750920", Offset = "0x74F920", VA = "0x180750920")]
	private void UpdateObjects()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60009B2")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public LedgeHelper()
	{
	}
}
