package flare.utils
{
   import flare.core.*;
   import flare.system.*;
   import flash.geom.*;
   import flash.utils.*;
   
   public class Surface3DUtils
   {
      
      public function Surface3DUtils()
      {
         super();
      }
      
      public static function buildPolys(surface:Surface3D, force:Boolean = false) : Vector.<Poly3D>
      {
         var v0:Vector3D = null;
         var v1:Vector3D = null;
         var v2:Vector3D = null;
         var c:uint = 0;
         var b:uint = 0;
         var a:uint = 0;
         var p:Poly3D = null;
         if(Boolean(surface.polys) && force == false)
         {
            return surface.polys;
         }
         surface.polys = new Vector.<Poly3D>();
         if(surface.numTriangles == -1)
         {
            surface.numTriangles = surface.indexVector.length / 3;
         }
         var index:Vector.<uint> = surface.indexVector;
         var vertex:Vector.<Number> = surface.vertexVector;
         var start:int = 0;
         var end:int = int(surface.indexVector.length);
         var position:int = surface.offset[Surface3D.POSITION];
         var uv:int = surface.offset[Surface3D.UV0] != -1 ? surface.offset[Surface3D.UV0] : surface.offset[Surface3D.UV1];
         var i:* = 0;
         if(uv == -1)
         {
            uv = 0;
         }
         while(i < end)
         {
            c = index[i++] * surface.sizePerVertex;
            b = index[i++] * surface.sizePerVertex;
            a = index[i++] * surface.sizePerVertex;
            v0 = new Vector3D(vertex[a + position],vertex[a + 1 + position],vertex[a + 2 + position]);
            v1 = new Vector3D(vertex[b + position],vertex[b + 1 + position],vertex[b + 2 + position]);
            v2 = new Vector3D(vertex[c + position],vertex[c + 1 + position],vertex[c + 2 + position]);
            p = new Poly3D(v0,v1,v2);
            if(uv != -1)
            {
               p.uv0 = new Point(vertex[a + uv],vertex[a + 1 + uv]);
               p.uv1 = new Point(vertex[b + uv],vertex[b + 1 + uv]);
               p.uv2 = new Point(vertex[c + uv],vertex[c + 1 + uv]);
            }
            surface.polys.push(p);
         }
         surface.updateBoundings();
         return surface.polys;
      }
      
      public static function flipNormals(surface:Surface3D) : void
      {
         var index:* = 0;
         var offset:int = surface.offset[Surface3D.NORMAL];
         if(offset == -1)
         {
            return;
         }
         var used:Array = [];
         var start:int = surface.firstIndex;
         var end:int = surface.numTriangles < 0 ? int(surface.indexVector.length) : int(start + surface.numTriangles * 3);
         for(var i:int = start; i < end; i++)
         {
            index = int(surface.indexVector[i]);
            if(!used[index])
            {
               used[index] = true;
               index = int(index * surface.sizePerVertex + offset);
               surface.vertexVector[index] = -surface.vertexVector[index++];
               surface.vertexVector[index] = -surface.vertexVector[index++];
               surface.vertexVector[index] = -surface.vertexVector[index];
            }
         }
      }
      
      public static function transform(surface:Surface3D, matrix:Matrix3D, firstIndex:int = -1, numTriangles:int = -1) : void
      {
         var index:* = 0;
         var x:Number = NaN;
         var y:Number = NaN;
         var z:Number = NaN;
         var position:int = surface.offset[Surface3D.POSITION];
         var normals:int = surface.offset[Surface3D.NORMAL];
         var used:Array = [];
         var start:int = firstIndex == -1 ? surface.firstIndex : firstIndex;
         var end:int = surface.numTriangles < 0 ? int(surface.indexVector.length) : int(start + surface.numTriangles * 3);
         if(numTriangles != -1)
         {
            end = start + numTriangles * 3;
         }
         var right:Vector3D = new Vector3D();
         matrix.copyRowTo(0,right);
         var up:Vector3D = new Vector3D();
         matrix.copyRowTo(1,up);
         var dir:Vector3D = new Vector3D();
         matrix.copyRowTo(2,dir);
         var pos:Vector3D = new Vector3D();
         matrix.copyColumnTo(3,pos);
         var normal:Vector3D = new Vector3D();
         var indices:Vector.<uint> = surface.indexVector;
         var vertex:Vector.<Number> = surface.vertexVector;
         var sizePerVertex:int = surface.sizePerVertex;
         for(var i:int = start; i < end; i++)
         {
            index = int(indices[i]);
            if(used[index] == undefined)
            {
               used[index] = true;
               index = int(index * sizePerVertex + position);
               x = vertex[index];
               y = vertex[index + 1];
               z = vertex[index + 2];
               var _loc23_:Number;
               vertex[_loc23_ = index++] = pos.x + x * right.x + y * right.y + z * right.z;
               var _loc24_:Number;
               vertex[_loc24_ = index++] = pos.y + x * up.x + y * up.y + z * up.z;
               vertex[index] = pos.z + x * dir.x + y * dir.y + z * dir.z;
               if(normals >= 0)
               {
                  index = int(indices[i] * sizePerVertex + normals);
                  normal.x = vertex[index];
                  normal.y = vertex[index + 1];
                  normal.z = vertex[index + 2];
                  normal.normalize();
                  var _loc25_:Number;
                  vertex[_loc25_ = index++] = normal.x * right.x + normal.y * right.y + normal.z * right.z;
                  var _loc26_:Number;
                  vertex[_loc26_ = index++] = normal.x * up.x + normal.y * up.y + normal.z * up.z;
                  vertex[index] = normal.x * dir.x + normal.y * dir.y + normal.z * dir.z;
               }
            }
         }
         if(surface.vertexBuffer)
         {
            surface.vertexBuffer.uploadFromVector(surface.vertexVector,0,surface.vertexVector.length / surface.sizePerVertex);
         }
      }
      
      public static function concat(source:Surface3D, dest:Surface3D) : void
      {
         var index:int = 0;
         var srcOffset:int = 0;
         var dstOffset:int = 0;
         var e:int = 0;
         var offset:int = dest.vertexVector.length / dest.sizePerVertex;
         var size:int = dest.sizePerVertex;
         var start:int = source.firstIndex;
         var end:int = source.numTriangles < 0 ? int(source.indexVector.length) : int(start + source.numTriangles * 3);
         var srcIndex:Vector.<uint> = source.indexVector;
         var dstIndex:Vector.<uint> = dest.indexVector;
         var srcVertex:Vector.<Number> = source.vertexVector;
         var dstVertex:Vector.<Number> = dest.vertexVector;
         for(var i:int = start; i < end; i++)
         {
            index = int(srcIndex[i]);
            dstIndex.push(index + offset);
            srcOffset = index * size;
            dstOffset = offset * size + srcOffset;
            if(dstVertex.length < dstOffset)
            {
               dstVertex.length = dstOffset;
            }
            for(e = 0; e < size; e++)
            {
               dstVertex[dstOffset + e] = srcVertex[srcOffset + e];
            }
         }
         dest.firstIndex = 0;
         dest.numTriangles = dest.indexVector.length / 3;
         dest.polys = null;
         dest.bounds = null;
      }
      
      public static function buildTangentsAndBitangents(surface:Surface3D) : void
      {
         var i0:int = 0;
         var i1:int = 0;
         var i2:int = 0;
         var p0index:int = 0;
         var p1index:int = 0;
         var p2index:int = 0;
         var u0Index:int = 0;
         var u1Index:int = 0;
         var u2Index:int = 0;
         var x1:Number = NaN;
         var x2:Number = NaN;
         var y1:Number = NaN;
         var y2:Number = NaN;
         var z1:Number = NaN;
         var z2:Number = NaN;
         var s1:Number = NaN;
         var s2:Number = NaN;
         var t1:Number = NaN;
         var t2:Number = NaN;
         var aux:Number = NaN;
         var iS:int = 0;
         var i6:int = 0;
         var offset:Vector.<int> = surface.offset;
         var vertexVector:Vector.<Number> = surface.vertexVector;
         var indexVector:Vector.<uint> = surface.indexVector;
         var sizePerVertex:int = surface.sizePerVertex;
         if(surface.hasVertexData(Surface3D.TANGENT))
         {
            return;
         }
         if(surface.hasVertexData(Surface3D.BITANGENT))
         {
            return;
         }
         if(!surface.hasVertexData(Surface3D.NORMAL))
         {
            throw "Surface " + surface.name + " does not have normals needed to generate tangent vectors.";
         }
         if(!surface.hasVertexData(Surface3D.UV0))
         {
            throw "Surface " + surface.name + " does not have Uv\'s channel needed to generate tangeent vectors.";
         }
         var tangentVector:Vector.<Number> = new Vector.<Number>(vertexVector.length / sizePerVertex * 3);
         var bitangentVector:Vector.<Number> = new Vector.<Number>(vertexVector.length / sizePerVertex * 3);
         var p0:Vector3D = new Vector3D();
         var p1:Vector3D = new Vector3D();
         var p2:Vector3D = new Vector3D();
         var tanDir:Vector3D = new Vector3D();
         var bitanDir:Vector3D = new Vector3D();
         var u0:Point = new Point();
         var u1:Point = new Point();
         var u2:Point = new Point();
         var p:int = offset[Surface3D.POSITION];
         var u:int = offset[Surface3D.UV0];
         var n:int = offset[Surface3D.NORMAL];
         if(u == -1)
         {
            trace("Warning!, Surface " + surface.name + " does not have Uv\'s channel needed to generate tangeent vectors.");
            u = 0;
         }
         if(n == -1)
         {
            trace("Warning!, Surface " + surface.name + " does not have normals needed to generate tangent vectors.");
            n = 0;
         }
         var iLength:int = int(indexVector.length);
         for(var i:int = 0; i < iLength; i += 3)
         {
            i0 = int(indexVector[i]);
            i1 = int(indexVector[i + 1]);
            i2 = int(indexVector[i + 2]);
            p0index = i0 * sizePerVertex + p;
            p1index = i1 * sizePerVertex + p;
            p2index = i2 * sizePerVertex + p;
            u0Index = i0 * sizePerVertex + u;
            u1Index = i1 * sizePerVertex + u;
            u2Index = i2 * sizePerVertex + u;
            p0.setTo(vertexVector[p0index],vertexVector[p0index + 1],vertexVector[p0index + 2]);
            p1.setTo(vertexVector[p1index],vertexVector[p1index + 1],vertexVector[p1index + 2]);
            p2.setTo(vertexVector[p2index],vertexVector[p2index + 1],vertexVector[p2index + 2]);
            x1 = p1.x - p0.x;
            x2 = p2.x - p0.x;
            y1 = p1.y - p0.y;
            y2 = p2.y - p0.y;
            z1 = p1.z - p0.z;
            z2 = p2.z - p0.z;
            u0.setTo(vertexVector[u0Index],-vertexVector[u0Index + 1]);
            u1.setTo(vertexVector[u1Index],-vertexVector[u1Index + 1]);
            u2.setTo(vertexVector[u2Index],-vertexVector[u2Index + 1]);
            s1 = u1.x - u0.x;
            s2 = u2.x - u0.x;
            t1 = u1.y - u0.y;
            t2 = u2.y - u0.y;
            aux = 1 / (s1 * t2 - s2 * t1);
            tanDir.setTo((t2 * x1 - t1 * x2) * aux,(t2 * y1 - t1 * y2) * aux,(t2 * z1 - t1 * z2) * aux);
            bitanDir.setTo((s1 * x2 - s2 * x1) * aux,(s1 * y2 - s2 * y1) * aux,(s1 * z2 - s2 * z1) * aux);
            tangentVector[i0 * 3] += tanDir.x;
            tangentVector[i0 * 3 + 1] += tanDir.y;
            tangentVector[i0 * 3 + 2] += tanDir.z;
            tangentVector[i1 * 3] += tanDir.x;
            tangentVector[i1 * 3 + 1] += tanDir.y;
            tangentVector[i1 * 3 + 2] += tanDir.z;
            tangentVector[i2 * 3] += tanDir.x;
            tangentVector[i2 * 3 + 1] += tanDir.y;
            tangentVector[i2 * 3 + 2] += tanDir.z;
            bitangentVector[i0 * 3] += bitanDir.x;
            bitangentVector[i0 * 3 + 1] += bitanDir.y;
            bitangentVector[i0 * 3 + 2] += bitanDir.z;
            bitangentVector[i1 * 3] += bitanDir.x;
            bitangentVector[i1 * 3 + 1] += bitanDir.y;
            bitangentVector[i1 * 3 + 2] += bitanDir.z;
            bitangentVector[i2 * 3] += bitanDir.x;
            bitangentVector[i2 * 3 + 1] += bitanDir.y;
            bitangentVector[i2 * 3 + 2] += bitanDir.z;
         }
         var buffers:Surface3D = new Surface3D("tangents/bitangents : " + surface.name);
         buffers.addVertexData(Surface3D.TANGENT,3,tangentVector);
         buffers.addVertexData(Surface3D.BITANGENT,3,bitangentVector);
         var buffersVector:Vector.<Number> = buffers.vertexVector;
         vertexVector = surface.vertexVector;
         sizePerVertex = surface.sizePerVertex;
         var t:int = 0;
         var b:int = 3;
         var normal:Vector3D = new Vector3D();
         var tangent:Vector3D = new Vector3D();
         var bitangent:Vector3D = new Vector3D();
         var auxv:Vector3D = new Vector3D();
         var start:int = 0;
         var end:int = vertexVector.length / sizePerVertex;
         for(i = start; i < end; i++)
         {
            iS = i * sizePerVertex;
            i6 = i * 6;
            normal.setTo(vertexVector[iS + n],vertexVector[iS + n + 1],vertexVector[iS + n + 2]);
            tangent.setTo(buffersVector[i6 + t],buffersVector[i6 + t + 1],buffersVector[i6 + t + 2]);
            bitangent.setTo(buffersVector[i6 + b],buffersVector[i6 + b + 1],buffersVector[i6 + b + 2]);
            auxv.copyFrom(normal);
            auxv.scaleBy(normal.dotProduct(tangent));
            tangent = tangent.subtract(auxv);
            tangent.normalize();
            auxv.copyFrom(normal);
            auxv.scaleBy(normal.dotProduct(bitangent));
            bitangent = bitangent.subtract(auxv);
            bitangent.normalize();
            buffersVector[i * 6 + t] = tangent.x;
            buffersVector[i * 6 + t + 1] = tangent.y;
            buffersVector[i * 6 + t + 2] = tangent.z;
            buffersVector[i * 6 + b] = bitangent.x;
            buffersVector[i * 6 + b + 1] = bitangent.y;
            buffersVector[i * 6 + b + 2] = bitangent.z;
         }
         surface.sources[Surface3D.TANGENT] = buffers;
         surface.sources[Surface3D.BITANGENT] = buffers;
      }
      
      public static function compress(surf:Surface3D, vertex:Vector.<Number> = null, indices:Vector.<uint> = null) : void
      {
         var hash:int = 0;
         var arr:Array = null;
         var v:int = 0;
         var pass:Boolean = false;
         var v0:uint = 0;
         var v1:uint = 0;
         var b:int = 0;
         var l:* = 0;
         var vertexVector:Vector.<Number> = surf.vertexVector;
         var indexVector:Vector.<uint> = surf.indexVector;
         var sizePerVertex:int = surf.sizePerVertex;
         var table:Array = [];
         var length:int = int(vertexVector.length);
         var index:uint = 0;
         var n:int = 0;
         for(n = 0; n < length; n += sizePerVertex)
         {
            hash = vertexVector[n] * 100000;
            if(!table[hash])
            {
               table[hash] = [index];
            }
            else
            {
               (table[hash] as Array).push(index);
            }
            index++;
         }
         var iVector:Vector.<uint> = new Vector.<uint>(indexVector.length);
         var vVector:Vector.<Number> = new Vector.<Number>();
         var pack:Array = new Array();
         var packIndex:* = 0;
         length = int(indexVector.length);
         for(n = 0; n < length; n++)
         {
            index = indexVector[n];
            hash = vertexVector[index * sizePerVertex] * 100000;
            arr = table[hash] as Array;
            for each(v in arr)
            {
               pass = true;
               v0 = v * sizePerVertex;
               v1 = index * sizePerVertex;
               for(b = 0; b < sizePerVertex; b++)
               {
                  if(vertexVector[v0 + b] != vertexVector[v1 + b])
                  {
                     pass = false;
                     break;
                  }
               }
               if(pass)
               {
                  if(pack[v] == undefined)
                  {
                     v1 = v0 + sizePerVertex;
                     for(l = int(vVector.length); v0 < v1; )
                     {
                        var _loc25_:Number;
                        vVector[_loc25_ = l++] = vertexVector[v0++];
                     }
                     pack[v] = packIndex++;
                  }
                  iVector[n] = pack[v] as uint;
                  break;
               }
            }
         }
         surf.vertexBytes = null;
         surf.indexBytes = null;
         surf.vertexVector = vertex || vVector;
         surf.indexVector = indices || iVector;
         surf.download();
      }
   }
}

