using System;
using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Serialization;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x2000089")]
public class JK3DAtlas : ScriptableObject, ISerializationCallbackReceiver
{
	[Cpp2IlInjected.Token(Token = "0x200008A")]
	[Flags]
	public enum MeshAttribute
	{
		[Cpp2IlInjected.Token(Token = "0x40001C9")]
		Normals = 1,
		[Cpp2IlInjected.Token(Token = "0x40001CA")]
		Tangents = 2,
		[Cpp2IlInjected.Token(Token = "0x40001CB")]
		Colors = 4,
		[Cpp2IlInjected.Token(Token = "0x40001CC")]
		TexCoords = 8,
		[Cpp2IlInjected.Token(Token = "0x40001CD")]
		TexCoord2s = 0x10
	}

	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x200008B")]
	public struct AdditionalTexture
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x40001CE")]
		public string shaderProperty;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x40001CF")]
		public Texture texture;
	}

	[Cpp2IlInjected.Token(Token = "0x200008C")]
	private struct TextureGroup
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x40001D0")]
		public Texture2D albedo;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x40001D1")]
		public Color vertexColour;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x40001D2")]
		public Texture2D specularSmoothness;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x40001D3")]
		public Color specularColor;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x40001D4")]
		public Texture2D emissive;

		[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
		[Cpp2IlInjected.Token(Token = "0x40001D5")]
		public Texture2D normal;

		[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
		[Cpp2IlInjected.Token(Token = "0x40001D6")]
		public Texture2D mask;

		[Cpp2IlInjected.Token(Token = "0x6000285")]
		[Cpp2IlInjected.Address(RVA = "0x3E0750", Offset = "0x3DF750", VA = "0x1803E0750")]
		public TextureGroup(Texture2D _albedo, Color _vertex, Texture2D _specularSmoothness, Color _specular, Texture2D _emissive, Texture2D _normal, Texture2D _mask)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000286")]
		[Cpp2IlInjected.Address(RVA = "0x3E0790", Offset = "0x3DF790", VA = "0x1803E0790", Slot = "2")]
		public override int GetHashCode()
		{
			return default(int);
		}

		[Cpp2IlInjected.Token(Token = "0x6000287")]
		[Cpp2IlInjected.Address(RVA = "0x3E07C0", Offset = "0x3DF7C0", VA = "0x1803E07C0", Slot = "0")]
		public override bool Equals(object obj)
		{
			return default(bool);
		}
	}

	[NonSerialized]
	[Cpp2IlInjected.Token(Token = "0x40001BF")]
	public static bool ForceJK3DRefNotToSync;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40001C0")]
	public bool lightmapBatch;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x40001C1")]
	[FormerlySerializedAs("renderQueue")]
	public int renderQueueStatic;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40001C2")]
	public int renderQueueDynamic;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x40001C3")]
	public MeshAttribute meshAttributes;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40001C4")]
	public List<AdditionalTexture> additionalTextures;

	[Cpp2IlInjected.Token(Token = "0x40001C5")]
	private const string kAtlasDataFolderName = "AtlasData";

	[Cpp2IlInjected.Token(Token = "0x40001C6")]
	private const string kAtlasTexturesFolderName = "AtlasTextures";

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40001C7")]
	[HideInInspector]
	public JK3DAtlas targetMergeAtlas;

	[Cpp2IlInjected.Token(Token = "0x6000282")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "4")]
	public void OnBeforeSerialize()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000283")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
	public void OnAfterDeserialize()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000284")]
	[Cpp2IlInjected.Address(RVA = "0x3E0660", Offset = "0x3DF660", VA = "0x1803E0660")]
	public JK3DAtlas()
	{
	}
}
