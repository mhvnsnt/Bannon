using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Serialization;

[Cpp2IlInjected.Token(Token = "0x2000006")]
[ExecuteAlways]
public class AnimationSpline : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x2000007")]
	public enum AnimationSplineClip
	{
		[Cpp2IlInjected.Token(Token = "0x4000026")]
		Run,
		[Cpp2IlInjected.Token(Token = "0x4000027")]
		TurnLeft,
		[Cpp2IlInjected.Token(Token = "0x4000028")]
		TurnRight
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400000A")]
	[SerializeField]
	private GameObject TangentPrefab;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400000B")]
	[SerializeField]
	private GameObject NodePrefab;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400000C")]
	[SerializeField]
	private AnimationSplineScriptableObject data;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400000D")]
	private float editorDeltaTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400000E")]
	private double lastTimeSinceStartup;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x400000F")]
	[SerializeField]
	private List<AnimationSplineNode> nodes;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4000010")]
	[SerializeField]
	private GameObject Actor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4000011")]
	[SerializeField]
	private Material GhostMaterial;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4000012")]
	[SerializeField]
	private float stoppingDistance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x5C")]
	[Cpp2IlInjected.Token(Token = "0x4000013")]
	[SerializeField]
	private float turnSpeed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4000014")]
	private Animator ghostPreviewAnimator;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4000015")]
	private Animator actorAnimator;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4000016")]
	private int nextBezierPointIndex;

	[Cpp2IlInjected.FieldOffset(Offset = "0x74")]
	[Cpp2IlInjected.Token(Token = "0x4000017")]
	private Vector3 nextBezierPoint;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4000018")]
	private int nextNodeIndex;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x4000019")]
	private AnimationSplineNode nextNode;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x400001A")]
	private AnimationSplineNode currentNode;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x400001B")]
	private int currentBezierIndex;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA0")]
	[Cpp2IlInjected.Token(Token = "0x400001C")]
	[FormerlySerializedAs("TestBezierData")]
	public BezierData CurrentBezierData;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA8")]
	[Cpp2IlInjected.Token(Token = "0x400001D")]
	[SerializeField]
	private bool ClosedLoop;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA9")]
	[Cpp2IlInjected.Token(Token = "0x400001E")]
	private bool closedLoopLastValue;

	[Cpp2IlInjected.FieldOffset(Offset = "0xAA")]
	[Cpp2IlInjected.Token(Token = "0x400001F")]
	private bool ActorNullLast;

	[Cpp2IlInjected.FieldOffset(Offset = "0xAB")]
	[Cpp2IlInjected.Token(Token = "0x4000020")]
	[SerializeField]
	private bool PingPong;

	[Cpp2IlInjected.FieldOffset(Offset = "0xAC")]
	[Cpp2IlInjected.Token(Token = "0x4000021")]
	private bool PingPongLastValue;

	[Cpp2IlInjected.FieldOffset(Offset = "0xAD")]
	[Cpp2IlInjected.Token(Token = "0x4000022")]
	private bool pingPongReverse;

	[Cpp2IlInjected.FieldOffset(Offset = "0xAE")]
	[Cpp2IlInjected.Token(Token = "0x4000023")]
	private bool isSetup;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB0")]
	[Cpp2IlInjected.Token(Token = "0x4000024")]
	private AnimationSplineClip lastAnimationClip;

	[Cpp2IlInjected.Token(Token = "0x6000010")]
	[Cpp2IlInjected.Address(RVA = "0x3BE880", Offset = "0x3BD880", VA = "0x1803BE880")]
	public bool IsSetup()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000011")]
	[Cpp2IlInjected.Address(RVA = "0x3BE890", Offset = "0x3BD890", VA = "0x1803BE890")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000012")]
	[Cpp2IlInjected.Address(RVA = "0x3BEAB0", Offset = "0x3BDAB0", VA = "0x1803BEAB0")]
	public void Reset()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000013")]
	[Cpp2IlInjected.Address(RVA = "0x3BEB00", Offset = "0x3BDB00", VA = "0x1803BEB00")]
	private int GetNewBezierCount()
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6000014")]
	[Cpp2IlInjected.Address(RVA = "0x3BEAB0", Offset = "0x3BDAB0", VA = "0x1803BEAB0")]
	private void Init()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000015")]
	[Cpp2IlInjected.Address(RVA = "0x3BEAB0", Offset = "0x3BDAB0", VA = "0x1803BEAB0")]
	public void ApplyNewInspectorValues()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000016")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void RemoveLeftoverCurves(bool forceRemove = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000017")]
	[Cpp2IlInjected.Address(RVA = "0x3BEB50", Offset = "0x3BDB50", VA = "0x1803BEB50")]
	public List<BezierData> GetBezierCurves()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000018")]
	[Cpp2IlInjected.Address(RVA = "0x3BEB70", Offset = "0x3BDB70", VA = "0x1803BEB70")]
	private bool IsRunningFoward()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000019")]
	[Cpp2IlInjected.Address(RVA = "0x3BECC0", Offset = "0x3BDCC0", VA = "0x1803BECC0")]
	private Animator GetAnimator()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600001A")]
	[Cpp2IlInjected.Address(RVA = "0x3BED20", Offset = "0x3BDD20", VA = "0x1803BED20")]
	private GameObject GetActor()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600001B")]
	[Cpp2IlInjected.Address(RVA = "0x3BEAB0", Offset = "0x3BDAB0", VA = "0x1803BEAB0")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600001C")]
	[Cpp2IlInjected.Address(RVA = "0x3BED90", Offset = "0x3BDD90", VA = "0x1803BED90")]
	public List<AnimationSplineNode> GetNodes()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600001D")]
	[Cpp2IlInjected.Address(RVA = "0x3BEDA0", Offset = "0x3BDDA0", VA = "0x1803BEDA0")]
	private void IncrementNextBezierPoint()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600001E")]
	[Cpp2IlInjected.Address(RVA = "0x3BF6B0", Offset = "0x3BE6B0", VA = "0x1803BF6B0")]
	private void IncrementNode()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600001F")]
	[Cpp2IlInjected.Address(RVA = "0x3BFAB0", Offset = "0x3BEAB0", VA = "0x1803BFAB0")]
	private AnimationSplineClip GetCurrentAnimationClip()
	{
		return default(AnimationSplineClip);
	}

	[Cpp2IlInjected.Token(Token = "0x6000020")]
	[Cpp2IlInjected.Address(RVA = "0x3BFAD0", Offset = "0x3BEAD0", VA = "0x1803BFAD0")]
	private AnimationSplineClip GetNextAnimationClip()
	{
		return default(AnimationSplineClip);
	}

	[Cpp2IlInjected.Token(Token = "0x6000021")]
	[Cpp2IlInjected.Address(RVA = "0x3BFBD0", Offset = "0x3BEBD0", VA = "0x1803BFBD0")]
	private BezierData GetNextBezierData()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000022")]
	[Cpp2IlInjected.Address(RVA = "0x3BFCC0", Offset = "0x3BECC0", VA = "0x1803BFCC0")]
	private int GetCurrentNodeIndex()
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6000023")]
	[Cpp2IlInjected.Address(RVA = "0x3BEAB0", Offset = "0x3BDAB0", VA = "0x1803BEAB0")]
	private void EditorUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000024")]
	[Cpp2IlInjected.Address(RVA = "0x3BFD10", Offset = "0x3BED10", VA = "0x1803BFD10")]
	private void CheckProgress()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000025")]
	[Cpp2IlInjected.Address(RVA = "0x3C0310", Offset = "0x3BF310", VA = "0x1803C0310")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000026")]
	[Cpp2IlInjected.Address(RVA = "0x3BEAB0", Offset = "0x3BDAB0", VA = "0x1803BEAB0")]
	private void SetEditorDeltaTime()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000027")]
	[Cpp2IlInjected.Address(RVA = "0x3BEAB0", Offset = "0x3BDAB0", VA = "0x1803BEAB0")]
	private void CreateGhost()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000028")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public void AddNode()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000029")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public void RemoveNode()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600002A")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public void DuplicateSpline()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600002B")]
	[Cpp2IlInjected.Address(RVA = "0x3C0380", Offset = "0x3BF380", VA = "0x1803C0380")]
	public bool GetPingPongStatus()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600002C")]
	[Cpp2IlInjected.Address(RVA = "0x3C0390", Offset = "0x3BF390", VA = "0x1803C0390")]
	public AnimationSpline()
	{
	}
}
