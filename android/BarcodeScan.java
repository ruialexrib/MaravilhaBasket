package pt.ruialexrib.maravilhabasket;

import android.app.*;
import android.graphics.SurfaceTexture;
import android.hardware.Camera;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.util.List;

// One camera and one frame at a time. No frames leave the camera thread.
@SuppressWarnings("deprecation")
final class BarcodeScan implements TextureView.SurfaceTextureListener {
 private final Main host;
 private final HandlerThread thread=new HandlerThread("BasketScanner");
 private final Handler worker;
 private final AlertDialog dialog;
 private final TextureView preview;
 private final RetailCode reader=new RetailCode();
 private volatile boolean closed;
 private Camera camera;
 private int width,height;
 BarcodeScan(Main host){
  this.host=host;
  thread.start();worker=new Handler(thread.getLooper());
  LinearLayout body=host.box(true);host.pad(body,16,6);
  preview=new TextureView(host);
  preview.setSurfaceTextureListener(this);
  host.add(body,preview,-1,Math.min(295,host.getResources().getConfiguration().screenHeightDp/2),0);
  host.add(body,host.label("Centra o código na imagem. Apenas o número será enviado ao Open Food Facts.",15,host.ink,false),-1,-2,10);
  dialog=new AlertDialog.Builder(host).setTitle("Ler código de barras").setView(body)
   .setNegativeButton("Cancelar",null).setNeutralButton("Não consigo ler",(d,i)->{
    close();host.scanFallback("Não foi possível ler o código.");
   }).create();
  dialog.setOnDismissListener(d->close());
 }
 void show(){dialog.show();}
 void close(){
  if(closed)return;
  closed=true;
  if(host.scanner==this)host.scanner=null;
  dialog.dismiss();
  worker.post(()->{
   if(camera!=null){try{camera.stopPreview();}catch(RuntimeException ignored){}camera.release();}
   thread.quitSafely();
  });
 }
 private void failed(){
  host.runOnUiThread(()->{
   if(closed)return;
   close();host.scanFallback("Não foi possível aceder à câmara.");
  });
 }
 @Override public void onSurfaceTextureAvailable(SurfaceTexture surface,int w,int h){
  int rotation=host.getWindowManager().getDefaultDisplay().getRotation()*90;
  worker.post(()->{
   if(closed)return;
   try{
    Camera.CameraInfo info=new Camera.CameraInfo();
    int id=0;
    for(int i=0;i<Camera.getNumberOfCameras();i++){
     Camera.getCameraInfo(i,info);
     if(info.facing==Camera.CameraInfo.CAMERA_FACING_BACK){id=i;break;}
    }
    Camera.getCameraInfo(id,info);
    camera=Camera.open(id);
    int angle=info.facing==Camera.CameraInfo.CAMERA_FACING_FRONT?
     (720-info.orientation-rotation)%360:(info.orientation-rotation+360)%360;
    camera.setDisplayOrientation(angle);
    Camera.Parameters p=camera.getParameters();
    Camera.Size size=p.getPreviewSize();
    double best=Double.MAX_VALUE;
    for(Camera.Size s:p.getSupportedPreviewSizes()){
     double score=Math.abs(s.width-1280)+Math.abs(s.height-720);
     if(score<best){best=score;size=s;}
    }
    width=size.width;height=size.height;
    p.setPreviewSize(width,height);
    p.setPreviewFormat(android.graphics.ImageFormat.NV21);
    List<String> modes=p.getSupportedFocusModes();
    if(modes.contains(Camera.Parameters.FOCUS_MODE_CONTINUOUS_PICTURE))p.setFocusMode(Camera.Parameters.FOCUS_MODE_CONTINUOUS_PICTURE);
    else if(modes.contains(Camera.Parameters.FOCUS_MODE_CONTINUOUS_VIDEO))p.setFocusMode(Camera.Parameters.FOCUS_MODE_CONTINUOUS_VIDEO);
    camera.setParameters(p);
    host.runOnUiThread(()->{
     if(closed)return;
     float ratio=angle%180==0?(float)width/height:(float)height/width;
     float scale=ratio*h/w;
     android.graphics.Matrix transform=new android.graphics.Matrix();
     transform.setScale(Math.max(1,scale),Math.max(1,1/scale),w/2f,h/2f);
     preview.setTransform(transform);
    });
    if(closed)return;
    camera.setPreviewTexture(surface);camera.startPreview();next();
   }catch(Exception e){failed();}
  });
 }
 private void next(){
  if(closed)return;
  try{
   camera.setOneShotPreviewCallback((data,c)->{
    if(closed)return;
    String code=null;
    try{if(data!=null)code=reader.decode(data,width,height);}catch(RuntimeException ignored){}
    if(code==null){worker.postDelayed(this::next,140);return;}
    final String found=code;
    host.runOnUiThread(()->{
     if(closed)return;
     close();host.lookupBarcode(found);
    });
   });
  }catch(RuntimeException e){failed();}
 }
 @Override public boolean onSurfaceTextureDestroyed(SurfaceTexture surface){close();return true;}
 @Override public void onSurfaceTextureSizeChanged(SurfaceTexture surface,int w,int h){}
 @Override public void onSurfaceTextureUpdated(SurfaceTexture surface){}
}
