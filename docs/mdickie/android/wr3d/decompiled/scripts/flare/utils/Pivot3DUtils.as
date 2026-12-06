package flare.utils
{
   import flare.basic.*;
   import flare.core.*;
   import flare.flsl.*;
   import flare.materials.*;
   import flare.modifiers.*;
   import flash.geom.*;
   import flash.utils.*;
   
   public class Pivot3DUtils
   {
      
      private static var _bounds:Boolean;
      
      private static var _added:Dictionary;
      
      private static var _tmp:Vector3D = new Vector3D();
      
      private static var _mr:Vector3D = new Vector3D();
      
      private static var _mu:Vector3D = new Vector3D();
      
      private static var _md:Vector3D = new Vector3D();
      
      private static var _center:Vector3D = new Vector3D();
      
      private static var _length:Vector3D = new Vector3D();
      
      private static var _transform:Matrix3D = new Matrix3D();
      
      public function Pivot3DUtils()
      {
         super();
      }
      
      public static function traceInfo(pivot:Pivot3D, includeMaterials:Boolean = false, includeChildren:Boolean = true) : void
      {
         traceChild(pivot,0,includeMaterials,includeChildren);
      }
      
      private static function traceChild(pivot:Pivot3D, level:int = 0, includeMaterials:Boolean = true, includeChildren:Boolean = true) : void
      {
         var mesh:Mesh3D = null;
         var s:Surface3D = null;
         var c:Pivot3D = null;
         var str:String = "";
         for(var i:int = 0; i < level; i++)
         {
            str += "--";
         }
         var extra:String = "";
         if(Boolean(pivot.frames) && pivot.frames.length > 0)
         {
            extra += pivot.frames.length + " frames";
         }
         trace(str + "> " + pivot.toString() + " name: " + pivot.name + " " + extra);
         if(pivot is Mesh3D && includeMaterials)
         {
            mesh = pivot as Mesh3D;
            for each(s in mesh.surfaces)
            {
               trace("  " + str + "> " + s.material,"name:" + s.material.name);
            }
         }
         if(includeChildren)
         {
            for each(c in pivot.children)
            {
               traceChild(c,level + 1,includeMaterials,includeChildren);
            }
         }
      }
      
      public static function setPositionWithReference(pivot:Pivot3D, x:Number, y:Number, z:Number, reference:Pivot3D, smooth:Number = 1) : void
      {
         _tmp.x = x;
         _tmp.y = y;
         _tmp.z = z;
         reference.localToGlobal(_tmp,_tmp);
         if(pivot.parent)
         {
            pivot.parent.globalToLocal(_tmp,_tmp);
         }
         pivot.setPosition(_tmp.x,_tmp.y,_tmp.z,smooth);
      }
      
      public static function lookAtWithReference(pivot:Pivot3D, x:Number, y:Number, z:Number, reference:Pivot3D, up:Vector3D = null, smooth:Number = 1) : void
      {
         _tmp.x = x;
         _tmp.y = y;
         _tmp.z = z;
         reference.localToGlobal(_tmp,_tmp);
         if(pivot.parent)
         {
            pivot.parent.globalToLocal(_tmp,_tmp);
         }
         pivot.lookAt(_tmp.x,_tmp.y,_tmp.z,up,smooth);
      }
      
      public static function getBounds(pivot:Pivot3D, out:Boundings3D = null, relativeTo:Pivot3D = null, includeChildren:Boolean = true) : Boundings3D
      {
         var dx:Number = NaN;
         var dy:Number = NaN;
         var dz:Number = NaN;
         if(!out)
         {
            out = new Boundings3D();
         }
         out.min.setTo(10000000,10000000,10000000);
         out.max.setTo(-10000000,-10000000,-10000000);
         _bounds = false;
         growBounds(relativeTo || pivot,pivot,out,includeChildren);
         if(_bounds)
         {
            out.length.x = out.max.x - out.min.x;
            out.length.y = out.max.y - out.min.y;
            out.length.z = out.max.z - out.min.z;
            out.center.x = out.length.x * 0.5 + out.min.x;
            out.center.y = out.length.y * 0.5 + out.min.y;
            out.center.z = out.length.z * 0.5 + out.min.z;
            dx = out.max.x - out.center.x;
            dy = out.max.y - out.center.y;
            dz = out.max.z - out.center.z;
            out.radius = Math.sqrt(dx * dx + dy * dy + dz * dz);
         }
         else
         {
            out.reset();
         }
         return out;
      }
      
      private static function growBounds(parent:Pivot3D, pivot:Pivot3D, out:Boundings3D, includeChildren:Boolean = true) : void
      {
         var bounds:Boundings3D = null;
         var x:Number = NaN;
         var y:Number = NaN;
         var z:Number = NaN;
         var child:Pivot3D = null;
         _bounds = true;
         if(pivot is Mesh3D)
         {
            bounds = Mesh3D(pivot).bounds;
         }
         else if(pivot is Shape3D)
         {
            bounds = Shape3D(pivot).bounds;
         }
         if(bounds)
         {
            _transform.copyFrom(pivot.world);
            _transform.append(parent.invWorld);
            _transform.copyColumnTo(0,_mr);
            _transform.copyColumnTo(1,_mu);
            _transform.copyColumnTo(2,_md);
            _center.x = (bounds.max.x + bounds.min.x) * 0.5;
            _center.y = (bounds.max.y + bounds.min.y) * 0.5;
            _center.z = (bounds.max.z + bounds.min.z) * 0.5;
            Matrix3DUtils.transformVector(_transform,_center,_center);
            _length.x = bounds.length.x * 0.5;
            _length.y = bounds.length.y * 0.5;
            _length.z = bounds.length.z * 0.5;
            Matrix3DUtils.deltaTransformVector(_transform,_length,_length);
            _mr.scaleBy(_mr.dotProduct(_length) / _mr.dotProduct(_mr));
            abs(_mr);
            _mu.scaleBy(_mu.dotProduct(_length) / _mu.dotProduct(_mu));
            abs(_mu);
            _md.scaleBy(_md.dotProduct(_length) / _md.dotProduct(_md));
            abs(_md);
            x = _mr.x + _mu.x + _md.x;
            y = _mr.y + _mu.y + _md.y;
            z = _mr.z + _mu.z + _md.z;
            if(x + _center.x > out.max.x)
            {
               out.max.x = x + _center.x;
            }
            if(-x + _center.x < out.min.x)
            {
               out.min.x = -x + _center.x;
            }
            if(y + _center.y > out.max.y)
            {
               out.max.y = y + _center.y;
            }
            if(-y + _center.y < out.min.y)
            {
               out.min.y = -y + _center.y;
            }
            if(z + _center.z > out.max.z)
            {
               out.max.z = z + _center.z;
            }
            if(-z + _center.z < out.min.z)
            {
               out.min.z = -z + _center.z;
            }
         }
         else
         {
            _center = pivot.world.position;
            if(_center.x > out.max.x)
            {
               out.max.x = _center.x;
            }
            if(_center.x < out.min.x)
            {
               out.min.x = _center.x;
            }
            if(_center.y > out.max.y)
            {
               out.max.y = _center.y;
            }
            if(_center.y < out.min.y)
            {
               out.min.y = _center.y;
            }
            if(_center.z > out.max.z)
            {
               out.max.z = _center.z;
            }
            if(_center.z < out.min.z)
            {
               out.min.z = _center.z;
            }
         }
         if(includeChildren)
         {
            for each(child in pivot.children)
            {
               growBounds(parent,child,out,includeChildren);
            }
         }
      }
      
      private static function abs(a:Vector3D) : void
      {
         if(a.x < 0)
         {
            a.x = -a.x;
         }
         if(a.y < 0)
         {
            a.y = -a.y;
         }
         if(a.z < 0)
         {
            a.z = -a.z;
         }
      }
      
      public static function setAnimations(dest:Pivot3D, source:Pivot3D) : void
      {
         var p:Pivot3D = null;
         var pivot:Pivot3D = null;
         if(dest.name == source.name)
         {
            dest.frames = source.frames;
            dest.labels = source.labels;
         }
         for each(p in dest.children)
         {
            pivot = source.getChildByName(p.name,0,false);
            if(pivot)
            {
               setAnimations(p,pivot);
            }
         }
      }
      
      public static function removeAnimations(pivot:Pivot3D, includeChildren:Boolean = true) : void
      {
         var mesh:Mesh3D = null;
         var skin:SkinModifier = null;
         var p:Pivot3D = null;
         pivot.frames = null;
         pivot.labels = {};
         if(pivot is Mesh3D)
         {
            mesh = pivot as Mesh3D;
            if(mesh.modifier is SkinModifier)
            {
               skin = mesh.modifier as SkinModifier;
               removeAnimations(skin.root,includeChildren);
            }
         }
         if(includeChildren)
         {
            for each(p in pivot.children)
            {
               removeAnimations(p,includeChildren);
            }
         }
      }
      
      public static function appendAnimation(dest:Pivot3D, animation:Pivot3D, label:String = null, includeMaterials:Boolean = false) : void
      {
         var label3D:Label3D = null;
         var from:int = getAnimationLength(dest);
         var length:int = getAnimationLength(animation);
         if(label)
         {
            label3D = new Label3D(label,from,from + length - 1);
         }
         _added = new Dictionary(true);
         appendAnimationAux(dest,animation,label3D,from,length,includeMaterials);
         normalizeFrames(dest,from + length);
         dest.play();
         _added = null;
      }
      
      private static function normalizeFrames(source:Pivot3D, length:int) : void
      {
         var p:Pivot3D = null;
         if(source is Mesh3D && Mesh3D(source).modifier is SkinModifier)
         {
            normalizeSkinFrames(SkinModifier(Mesh3D(source).modifier).root,length);
         }
         for each(p in source.children)
         {
            normalizeFrames(p,length);
         }
      }
      
      private static function normalizeSkinFrames(source:Pivot3D, length:int) : void
      {
         var p:Pivot3D = null;
         if(!source.frames)
         {
            source.frames = Vector.<Frame3D>([new Frame3D(source.transform.rawData)]);
         }
         if(source.frames.length < length)
         {
            while(source.frames.length < length)
            {
               source.frames.push(source.frames[0]);
            }
         }
         for each(p in source.children)
         {
            normalizeSkinFrames(p,length);
         }
      }
      
      private static function appendAnimationAux(dest:Pivot3D, animation:Pivot3D, label:Label3D, from:int, length:int, includeMaterials:Boolean = false) : void
      {
         var p:Pivot3D = null;
         var lb:* = undefined;
         var l:Label3D = null;
         var pivot:Pivot3D = getChildByNameAux(animation,dest.name);
         if(Boolean(pivot) && Boolean(pivot.frames))
         {
            if(!dest.frames)
            {
               dest.frames = new Vector.<Frame3D>();
            }
            if(!_added[dest])
            {
               _added[dest] = 1;
               dest.frames = dest.frames.concat(pivot.frames);
            }
            if(pivot.labels)
            {
               for(lb in pivot.labels)
               {
                  l = pivot.labels[lb];
                  dest.addLabel(new Label3D(l.name,l.from + from,l.to + from));
               }
            }
         }
         if(label)
         {
            dest.addLabel(label,false);
         }
         if(dest is Mesh3D)
         {
            if(Mesh3D(dest).modifier is SkinModifier)
            {
               if(!dest.frames)
               {
                  dest.frames = new Vector.<Frame3D>();
               }
               if(dest.frames.length == 0)
               {
                  dest.frames[0] = new Frame3D(dest.transform.rawData);
               }
               while(dest.frames.length <= from + length - 1)
               {
                  dest.frames.push(dest.frames[0]);
               }
               SkinModifier(Mesh3D(dest).modifier).totalFrames = dest.frames.length;
               appendAnimationAux(SkinModifier(Mesh3D(dest).modifier).root,animation,label,from,length,includeMaterials);
            }
         }
         for each(p in dest.children)
         {
            appendAnimationAux(p,animation,label,from,length,includeMaterials);
         }
      }
      
      private static function getAnimationLength(animation:Pivot3D, length:int = 0) : int
      {
         var c:Pivot3D = null;
         var l:int = 0;
         if(Boolean(animation.frames) && animation.frames.length > length)
         {
            length = int(animation.frames.length);
         }
         for each(c in animation.children)
         {
            l = getAnimationLength(c,length);
            if(l > length)
            {
               length = l;
            }
         }
         return length;
      }
      
      private static function getChildByNameAux(source:Pivot3D, name:String) : Pivot3D
      {
         var c:Pivot3D = null;
         var child:Pivot3D = null;
         if(source.name == name)
         {
            return source;
         }
         if(source is Mesh3D && Mesh3D(source).modifier is SkinModifier)
         {
            child = getChildByNameAux(SkinModifier(Mesh3D(source).modifier).root,name);
            if(child)
            {
               return child;
            }
         }
         for each(c in source.children)
         {
            child = getChildByNameAux(c,name);
            if(child)
            {
               return child;
            }
         }
         return null;
      }
      
      public static function getDistance(pivot1:Pivot3D, pivot2:Pivot3D) : Number
      {
         return Vector3D.distance(pivot1.world.position,pivot2.world.position);
      }
   }
}

