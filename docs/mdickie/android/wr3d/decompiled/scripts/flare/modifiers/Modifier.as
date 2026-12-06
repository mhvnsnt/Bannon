package flare.modifiers
{
   import flare.core.*;
   import flare.materials.*;
   import flare.system.*;
   import flash.display3D.*;
   import flash.geom.*;
   
   public class Modifier
   {
      
      public function Modifier()
      {
         super();
      }
      
      public function clone() : Modifier
      {
         return this;
      }
      
      public function draw(mesh:Mesh3D, material:Material3D = null) : void
      {
         var surf:Surface3D = null;
         Device3D.global.copyFrom(mesh.world);
         Device3D.worldViewProj.copyFrom(Device3D.global);
         Device3D.worldViewProj.append(Device3D.viewProj);
         ++Device3D.objectsDrawn;
         var l:int = int(mesh.surfaces.length);
         for(var i:int = 0; i < l; i++)
         {
            surf = mesh.surfaces[i];
            if(surf.visible)
            {
               (material || surf.material).draw(mesh,surf,surf.firstIndex,surf.numTriangles);
            }
         }
      }
   }
}

