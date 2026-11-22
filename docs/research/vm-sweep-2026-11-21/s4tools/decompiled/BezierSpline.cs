using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20000AD")]
[ExecuteInEditMode]
public class BezierSpline : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000235")]
	[SerializeField]
	private Vector3[] points;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000236")]
	[SerializeField]
	private BezierControlPointMode[] modes;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000237")]
	[SerializeField]
	private bool loop;

	[Cpp2IlInjected.Token(Token = "0x1700003B")]
	public bool Loop
	{
		[Cpp2IlInjected.Token(Token = "0x6000316")]
		[Cpp2IlInjected.Address(RVA = "0x3E68F0", Offset = "0x3E58F0", VA = "0x1803E68F0")]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x6000317")]
		[Cpp2IlInjected.Address(RVA = "0x3E6900", Offset = "0x3E5900", VA = "0x1803E6900")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700003C")]
	public int ControlPointCount
	{
		[Cpp2IlInjected.Token(Token = "0x6000318")]
		[Cpp2IlInjected.Address(RVA = "0x3E6970", Offset = "0x3E5970", VA = "0x1803E6970")]
		get
		{
			return default(int);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700003D")]
	public int CurveCount
	{
		[Cpp2IlInjected.Token(Token = "0x600031E")]
		[Cpp2IlInjected.Address(RVA = "0x3E7160", Offset = "0x3E6160", VA = "0x1803E7160")]
		get
		{
			return default(int);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6000319")]
	[Cpp2IlInjected.Address(RVA = "0x3E6990", Offset = "0x3E5990", VA = "0x1803E6990")]
	public Vector3 GetControlPoint(int index)
	{
		return default(Vector3);
	}

	[Cpp2IlInjected.Token(Token = "0x600031A")]
	[Cpp2IlInjected.Address(RVA = "0x3E69E0", Offset = "0x3E59E0", VA = "0x1803E69E0")]
	public void SetControlPoint(int index, Vector3 point)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600031B")]
	[Cpp2IlInjected.Address(RVA = "0x3E6D30", Offset = "0x3E5D30", VA = "0x1803E6D30")]
	public BezierControlPointMode GetControlPointMode(int index)
	{
		return default(BezierControlPointMode);
	}

	[Cpp2IlInjected.Token(Token = "0x600031C")]
	[Cpp2IlInjected.Address(RVA = "0x3E6D70", Offset = "0x3E5D70", VA = "0x1803E6D70")]
	public void SetControlPointMode(int index, BezierControlPointMode mode)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600031D")]
	[Cpp2IlInjected.Address(RVA = "0x3E6E20", Offset = "0x3E5E20", VA = "0x1803E6E20")]
	private void EnforceMode(int index)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600031F")]
	[Cpp2IlInjected.Address(RVA = "0x3E7190", Offset = "0x3E6190", VA = "0x1803E7190")]
	public Vector3 GetPoint(float t)
	{
		return default(Vector3);
	}

	[Cpp2IlInjected.Token(Token = "0x6000320")]
	[Cpp2IlInjected.Address(RVA = "0x3E7500", Offset = "0x3E6500", VA = "0x1803E7500")]
	public Vector3 GetVelocity(float t)
	{
		return default(Vector3);
	}

	[Cpp2IlInjected.Token(Token = "0x6000321")]
	[Cpp2IlInjected.Address(RVA = "0x3E7960", Offset = "0x3E6960", VA = "0x1803E7960")]
	public Vector3 GetDirection(float t)
	{
		return default(Vector3);
	}

	[Cpp2IlInjected.Token(Token = "0x6000322")]
	[Cpp2IlInjected.Address(RVA = "0x3E7A30", Offset = "0x3E6A30", VA = "0x1803E7A30")]
	public void AddCurve()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000323")]
	[Cpp2IlInjected.Address(RVA = "0x3E7C70", Offset = "0x3E6C70", VA = "0x1803E7C70")]
	public void Reset()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000324")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000325")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public BezierSpline()
	{
	}
}
