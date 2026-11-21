using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x2000071")]
[ExecuteInEditMode]
public class FixSkinning : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400017E")]
	public bool run;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400017F")]
	public SkinnedMeshRenderer BadSKM;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000180")]
	public SkinnedMeshRenderer GoodSKM;

	[Cpp2IlInjected.Token(Token = "0x6000227")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000228")]
	[Cpp2IlInjected.Address(RVA = "0x3DA390", Offset = "0x3D9390", VA = "0x1803DA390")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000229")]
	[Cpp2IlInjected.Address(RVA = "0x3DA3B0", Offset = "0x3D93B0", VA = "0x1803DA3B0")]
	private void Fix()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600022A")]
	[Cpp2IlInjected.Address(RVA = "0x3DB320", Offset = "0x3DA320", VA = "0x1803DB320")]
	private Transform FindInTrans(Transform root, string name)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600022B")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void FixTransform(Transform target)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600022C")]
	[Cpp2IlInjected.Address(RVA = "0x3DB650", Offset = "0x3DA650", VA = "0x1803DB650")]
	private void FixColliders(Transform target)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600022D")]
	[Cpp2IlInjected.Address(RVA = "0x3DB9A0", Offset = "0x3DA9A0", VA = "0x1803DB9A0")]
	private void FixBoxCollider(BoxCollider box, Vector3 fixedScale)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600022E")]
	[Cpp2IlInjected.Address(RVA = "0x3DBCF0", Offset = "0x3DACF0", VA = "0x1803DBCF0")]
	private void FixSphereCollider(SphereCollider sphere, Vector3 fixedScale)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600022F")]
	[Cpp2IlInjected.Address(RVA = "0x3DBF70", Offset = "0x3DAF70", VA = "0x1803DBF70")]
	private void FixCapsuleCollider(CapsuleCollider capsule, Vector3 fixedScale)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000230")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public FixSkinning()
	{
	}
}
