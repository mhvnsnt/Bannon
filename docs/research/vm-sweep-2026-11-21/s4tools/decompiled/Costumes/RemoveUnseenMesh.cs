using System;
using System.Collections.Generic;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using UnityEngine;

namespace Costumes;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x20004D6")]
public class RemoveUnseenMesh
{
	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x20004D7")]
	public class MeshiesToReduce
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001943")]
		public GameObject[] GameObjects;

		[Cpp2IlInjected.Token(Token = "0x6001B4F")]
		[Cpp2IlInjected.Address(RVA = "0x4F8110", Offset = "0x4F7110", VA = "0x1804F8110")]
		public MeshiesToReduce(GameObject[] gameObjects)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001B50")]
		[Cpp2IlInjected.Address(RVA = "0x4F8120", Offset = "0x4F7120", VA = "0x1804F8120")]
		private void BuildMeshiesToReduce(GameObject[] gameObjects)
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4001932")]
	public bool UseAvroagedNormails;

	[Cpp2IlInjected.FieldOffset(Offset = "0x11")]
	[Cpp2IlInjected.Token(Token = "0x4001933")]
	public bool AvroageTwordsCenterBounds;

	[Cpp2IlInjected.FieldOffset(Offset = "0x14")]
	[Cpp2IlInjected.Token(Token = "0x4001934")]
	public int ReduceHiddenFaces;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001935")]
	public float RaycastDistance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4001936")]
	public float RayInnerOffset;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001937")]
	public string LayerName;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001938")]
	public bool DestroyKeepInOutRoot;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001939")]
	public string KeepIn;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400193A")]
	public bool DebugRay;

	[Cpp2IlInjected.FieldOffset(Offset = "0x39")]
	[Cpp2IlInjected.Token(Token = "0x400193B")]
	public bool DebugDontDestory;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x400193C")]
	public float DebugRayTime;

	[Cpp2IlInjected.Token(Token = "0x400193D")]
	public static float PoisionOffsetY;

	[Cpp2IlInjected.Token(Token = "0x400193E")]
	public static int ObjectsToReduce;

	[Cpp2IlInjected.Token(Token = "0x400193F")]
	public static int ObjectsReduced;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001940")]
	public Vector3 BaseMeshRotationOffset;

	[Cpp2IlInjected.Token(Token = "0x4001941")]
	public static GameObject RootGameObject;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4C")]
	[Cpp2IlInjected.Token(Token = "0x4001942")]
	private int totalLevels;

	[Cpp2IlInjected.Token(Token = "0x6001B43")]
	[Cpp2IlInjected.Address(RVA = "0x4F3EE0", Offset = "0x4F2EE0", VA = "0x1804F3EE0")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001B44")]
	[Cpp2IlInjected.Address(RVA = "0x4F3F70", Offset = "0x4F2F70", VA = "0x1804F3F70")]
	public void RemoveUneseenMeshs(List<MeshiesToReduce> meshiesToReduces, [Optional] GameObject rootMesh)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001B45")]
	[Cpp2IlInjected.Address(RVA = "0x4F48C0", Offset = "0x4F38C0", VA = "0x1804F48C0")]
	public void RunThourghSkinnedMeshRenderes(List<GameObject[]> skinnedMeshObjectsList)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001B46")]
	[Cpp2IlInjected.Address(RVA = "0x4F6140", Offset = "0x4F5140", VA = "0x1804F6140")]
	private void cleanMeshies(GameObject rootGameObject, List<GameObject> gameObjectsToReduce)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001B47")]
	[Cpp2IlInjected.Address(RVA = "0x4F6470", Offset = "0x4F5470", VA = "0x1804F6470")]
	private void RemoveUnseenFaces(List<GameObject> gameObjects, int layer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001B48")]
	[Cpp2IlInjected.Address(RVA = "0x4F6980", Offset = "0x4F5980", VA = "0x1804F6980")]
	private static int[] CreateNewTriangles(bool[] selected, int[] triangles)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001B49")]
	[Cpp2IlInjected.Address(RVA = "0x4F6B10", Offset = "0x4F5B10", VA = "0x1804F6B10")]
	private bool[] reduceTrianglesSelection(int growBy, bool[] selected, int[] triangles)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001B4A")]
	[Cpp2IlInjected.Address(RVA = "0x4F6D00", Offset = "0x4F5D00", VA = "0x1804F6D00")]
	private bool[] UnseenFaces(GameObject go, Vector3[] verts, Vector3[] normals, int layer)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001B4B")]
	[Cpp2IlInjected.Address(RVA = "0x4F78C0", Offset = "0x4F68C0", VA = "0x1804F78C0")]
	private Vector3[] getAvroagedNormals(int[] triangles, Mesh mesh)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001B4C")]
	[Cpp2IlInjected.Address(RVA = "0x4F7B40", Offset = "0x4F6B40", VA = "0x1804F7B40")]
	private Vector3[] getAvroagedNormalsTwordsCenterBounds(int[] triangles, Mesh mesh)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001B4D")]
	[Cpp2IlInjected.Address(RVA = "0x4F8020", Offset = "0x4F7020", VA = "0x1804F8020")]
	public RemoveUnseenMesh()
	{
	}
}
