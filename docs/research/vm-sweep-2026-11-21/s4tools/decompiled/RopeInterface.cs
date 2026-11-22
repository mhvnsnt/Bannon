using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x200010B")]
public class RopeInterface : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x4000408")]
	public static string SEGMENT_PATH;

	[Cpp2IlInjected.Token(Token = "0x4000409")]
	public static string HANDLE_PATH;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400040A")]
	public int SegmentCount;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x400040B")]
	public int SegmentSides;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400040C")]
	public float SegmentOverlap;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x400040D")]
	public float SegmentWidthRatio;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400040E")]
	public int HandlesPerSegment;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400040F")]
	public Material Material;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000410")]
	public GameObject Template;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000411")]
	public GameObject EndsTemplate;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4000412")]
	public RopeAnchor RopeStart;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4000413")]
	public RopeAnchor RopeEnd;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4000414")]
	private float _TotalLength;

	[Cpp2IlInjected.FieldOffset(Offset = "0x5C")]
	[Cpp2IlInjected.Token(Token = "0x4000415")]
	private Vector3 _SegmentInterval;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4000416")]
	private List<Rigidbody> _Rigidbodies;

	[Cpp2IlInjected.Token(Token = "0x600055D")]
	[Cpp2IlInjected.Address(RVA = "0x54D940", Offset = "0x54C940", VA = "0x18054D940")]
	public void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600055E")]
	[Cpp2IlInjected.Address(RVA = "0x54D960", Offset = "0x54C960", VA = "0x18054D960")]
	public void BuildRope()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600055F")]
	[Cpp2IlInjected.Address(RVA = "0x54D980", Offset = "0x54C980", VA = "0x18054D980")]
	public void DestroyRope()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000560")]
	[Cpp2IlInjected.Address(RVA = "0x54E0C0", Offset = "0x54D0C0", VA = "0x18054E0C0")]
	public void ResetRigidbodies()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000561")]
	[Cpp2IlInjected.Address(RVA = "0x54E530", Offset = "0x54D530", VA = "0x18054E530")]
	public void SetKinematic(bool isKinematic)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000562")]
	[Cpp2IlInjected.Address(RVA = "0x54E6F0", Offset = "0x54D6F0", VA = "0x18054E6F0")]
	private void Init()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000563")]
	[Cpp2IlInjected.Address(RVA = "0x54E900", Offset = "0x54D900", VA = "0x18054E900")]
	private void CreateSegments()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000564")]
	[Cpp2IlInjected.Address(RVA = "0x54EEF0", Offset = "0x54DEF0", VA = "0x18054EEF0")]
	private void SetRopeSegmentConnections(GameObject current, GameObject prev)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000565")]
	[Cpp2IlInjected.Address(RVA = "0x54F160", Offset = "0x54E160", VA = "0x18054F160")]
	private void TryLoadFromTemplate(GameObject segmentGO, GameObject template)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000566")]
	[Cpp2IlInjected.Address(RVA = "0x54F260", Offset = "0x54E260", VA = "0x18054F260")]
	private bool TemplateIsValid()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000567")]
	[Cpp2IlInjected.Address(RVA = "0x54F3F0", Offset = "0x54E3F0", VA = "0x18054F3F0")]
	private GameObject CreateSegment(int index)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000568")]
	[Cpp2IlInjected.Address(RVA = "0x54FC70", Offset = "0x54EC70", VA = "0x18054FC70")]
	private void AddHandles(Transform childSeg)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000569")]
	[Cpp2IlInjected.Address(RVA = "0x54FF80", Offset = "0x54EF80", VA = "0x18054FF80")]
	private void DecorateSegment(Transform childSeg, int index)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600056A")]
	[Cpp2IlInjected.Address(RVA = "0x550480", Offset = "0x54F480", VA = "0x180550480")]
	private bool RopeAnchorsSetUp()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600056B")]
	[Cpp2IlInjected.Address(RVA = "0x550630", Offset = "0x54F630", VA = "0x180550630")]
	private void Debug_LoadSegmentRigidbodies()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600056C")]
	[Cpp2IlInjected.Address(RVA = "0x550910", Offset = "0x54F910", VA = "0x180550910")]
	public RopeInterface()
	{
	}
}
