using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Core;

[Cpp2IlInjected.Token(Token = "0x2000781")]
public class GlobalCameraMarker : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002655")]
	[HideInInspector]
	[SerializeField]
	public List<CMOffsets.CMOffset> CameraOffsets;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002656")]
	[SerializeField]
	public int priority;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4002657")]
	[SerializeField]
	public bool looping;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4002658")]
	[SerializeField]
	public float Distance_MinimumToTarget;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x4002659")]
	[SerializeField]
	public float Distance_MaximumToTarget;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400265A")]
	[SerializeField]
	public float RoundEnd_ZoomIn;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x400265B")]
	[SerializeField]
	public float RoundEnd_ZoomDuration;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400265C")]
	[SerializeField]
	public float RoundEnd_DistanceMultiplier;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x400265D")]
	[SerializeField]
	public Transform TrackingDummy;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x400265E")]
	[HideInInspector]
	public int GizmoCameraOffsetID;

	[Cpp2IlInjected.Token(Token = "0x400265F")]
	public static bool ShowAllNodes;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4C")]
	[Cpp2IlInjected.Token(Token = "0x4002660")]
	public float OrbitLerpSpeed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4002661")]
	[SerializeField]
	public bool OrbitStyle;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4002662")]
	private Color[] nodeColors;

	[Cpp2IlInjected.Token(Token = "0x6002DE2")]
	[Cpp2IlInjected.Address(RVA = "0x685BB0", Offset = "0x684BB0", VA = "0x180685BB0")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DE3")]
	[Cpp2IlInjected.Address(RVA = "0x685C20", Offset = "0x684C20", VA = "0x180685C20")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DE4")]
	[Cpp2IlInjected.Address(RVA = "0x685C80", Offset = "0x684C80", VA = "0x180685C80")]
	private void OnDrawGizmos()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DE5")]
	[Cpp2IlInjected.Address(RVA = "0x685FE0", Offset = "0x684FE0", VA = "0x180685FE0")]
	private void OnDrawGizmosSelected()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DE6")]
	[Cpp2IlInjected.Address(RVA = "0x686430", Offset = "0x685430", VA = "0x180686430")]
	private void DrawNodeGizmo(Vector3 selfTarget, int orientID, float distance)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DE7")]
	[Cpp2IlInjected.Address(RVA = "0x686720", Offset = "0x685720", VA = "0x180686720")]
	public void SetupCameraFromMarker(GlobalCamera camera)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DE8")]
	[Cpp2IlInjected.Address(RVA = "0x686B60", Offset = "0x685B60", VA = "0x180686B60")]
	public GlobalCameraMarker()
	{
	}
}
