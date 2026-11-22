using Cpp2IlInjected;
using UnityEngine;

namespace GB.View;

[Cpp2IlInjected.Token(Token = "0x200075D")]
public class StageCameraCoatsinkCopy : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40025B9")]
	public float updateFrequency;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x40025BA")]
	public Vector3 offset;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40025BB")]
	private Vector3 lastOffset;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x40025BC")]
	public Vector3 targetsCenter;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40025BD")]
	public float maxZoom;

	[Cpp2IlInjected.FieldOffset(Offset = "0x44")]
	[Cpp2IlInjected.Token(Token = "0x40025BE")]
	public float zoom;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40025BF")]
	public Transform[] targets;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x40025C0")]
	private Transform thisTransform;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x40025C1")]
	private Vector3 lastLookAtPosition;

	[Cpp2IlInjected.FieldOffset(Offset = "0x64")]
	[Cpp2IlInjected.Token(Token = "0x40025C2")]
	private Vector3 velocity1;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x40025C3")]
	private Vector3 velocity2;

	[Cpp2IlInjected.FieldOffset(Offset = "0x7C")]
	[Cpp2IlInjected.Token(Token = "0x40025C4")]
	public float smoothTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x40025C5")]
	public bool orbit;

	[Cpp2IlInjected.FieldOffset(Offset = "0x84")]
	[Cpp2IlInjected.Token(Token = "0x40025C6")]
	public float orbitSpeed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x40025C7")]
	private bool toggle;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x40025C8")]
	public GameObject controlsScreen;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x40025C9")]
	public Vector3 lookAtPosition;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA4")]
	[Cpp2IlInjected.Token(Token = "0x40025CA")]
	public Vector3 cameraPosition;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB0")]
	[Cpp2IlInjected.Token(Token = "0x40025CB")]
	public bool initialized;

	[Cpp2IlInjected.Token(Token = "0x6002CFC")]
	[Cpp2IlInjected.Address(RVA = "0x6740F0", Offset = "0x6730F0", VA = "0x1806740F0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002CFD")]
	[Cpp2IlInjected.Address(RVA = "0x674180", Offset = "0x673180", VA = "0x180674180")]
	private void LateUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002CFE")]
	[Cpp2IlInjected.Address(RVA = "0x674270", Offset = "0x673270", VA = "0x180674270")]
	private void UpdateCamera()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002CFF")]
	[Cpp2IlInjected.Address(RVA = "0x6742E0", Offset = "0x6732E0", VA = "0x1806742E0")]
	private void RefreshCameraTargets()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D00")]
	[Cpp2IlInjected.Address(RVA = "0x674760", Offset = "0x673760", VA = "0x180674760")]
	private void UpdateCenter()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D01")]
	[Cpp2IlInjected.Address(RVA = "0x6749A0", Offset = "0x6739A0", VA = "0x1806749A0")]
	private void UpdateZoom()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D02")]
	[Cpp2IlInjected.Address(RVA = "0x674B90", Offset = "0x673B90", VA = "0x180674B90")]
	private void UpdatePosition()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D03")]
	[Cpp2IlInjected.Address(RVA = "0x675180", Offset = "0x674180", VA = "0x180675180")]
	private void SetPosition()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D04")]
	[Cpp2IlInjected.Address(RVA = "0x675510", Offset = "0x674510", VA = "0x180675510")]
	public StageCameraCoatsinkCopy()
	{
	}
}
