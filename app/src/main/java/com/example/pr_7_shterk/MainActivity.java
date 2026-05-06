package com.example.pr_7_shterk;

import android.content.res.AssetFileDescriptor;
import android.content.res.AssetManager;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.io.IOException;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    // Звуковой движок
    private SoundPool mSoundPool;
    private AssetManager mAssetManager;

    // ID звуков для каждого животного
    private int mCatSound, mChickenSound, mCowSound, mDogSound, mDuckSound, mSheepSound;
    private int mStreamID;

    // Кнопки
    private ImageButton mCatButton, mChickenButton, mCowButton, mDogButton, mDuckButton, mSheepButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Инициализация SoundPool
        initSoundPool();

        // Загрузка звуковых файлов из папки assets
        loadSounds();

        // Привязка кнопок
        initButtons();
    }

    /**
     * Инициализация SoundPool в зависимости от версии Android
     */
    private void initSoundPool() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            // Для Android 5.0 и выше
            AudioAttributes audioAttributes = new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build();

            mSoundPool = new SoundPool.Builder()
                    .setMaxStreams(3)
                    .setAudioAttributes(audioAttributes)
                    .build();
        } else {
            // Для старых версий Android
            mSoundPool = new SoundPool(3, android.media.AudioManager.STREAM_MUSIC, 0);
        }
    }

    /**
     * Загрузка звуков из папки assets
     */
    private void loadSounds() {
        mAssetManager = getAssets();

        mCatSound = loadSound("cat.mp3");
        mChickenSound = loadSound("chicken.mp3");
        mCowSound = loadSound("cow.mp3");
        mDogSound = loadSound("dog.mp3");
        mDuckSound = loadSound("duck.mp3");
        mSheepSound = loadSound("sheep.mp3");
    }

    /**
     * Загрузка одного звукового файла
     */
    private int loadSound(String filename) {
        int soundID = 0;
        try {
            AssetFileDescriptor afd = mAssetManager.openFd(filename);
            soundID = mSoundPool.load(afd, 1);
            afd.close();
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Не удалось загрузить звук: " + filename, Toast.LENGTH_SHORT).show();
        }
        return soundID;
    }

    /**
     * Привязка кнопок
     */
    private void initButtons() {
        mCatButton = findViewById(R.id.image_cat);
        mChickenButton = findViewById(R.id.image_chicken);
        mCowButton = findViewById(R.id.image_cow);
        mDogButton = findViewById(R.id.image_dog);
        mDuckButton = findViewById(R.id.image_duck);
        mSheepButton = findViewById(R.id.image_sheep);

        mCatButton.setOnClickListener(this);
        mChickenButton.setOnClickListener(this);
        mCowButton.setOnClickListener(this);
        mDogButton.setOnClickListener(this);
        mDuckButton.setOnClickListener(this);
        mSheepButton.setOnClickListener(this);
    }

    /**
     * Обработка нажатий
     */
    @Override
    public void onClick(View v) {
        int id = v.getId();

        if (id == R.id.image_cat) {
            playSound(mCatSound, "Мяу!");
        } else if (id == R.id.image_chicken) {
            playSound(mChickenSound, "Ко-ко-ко!");
        } else if (id == R.id.image_cow) {
            playSound(mCowSound, "Му-у-у!");
        } else if (id == R.id.image_dog) {
            playSound(mDogSound, "Гав-гав!");
        } else if (id == R.id.image_duck) {
            playSound(mDuckSound, "Кря-кря!");
        } else if (id == R.id.image_sheep) {
            playSound(mSheepSound, "Бе-е-е!");
        }
    }

    /**
     * Воспроизведение звука
     */
    private void playSound(int soundID, String animalSound) {
        if (soundID > 0) {
            if (mStreamID != 0) {
                mSoundPool.stop(mStreamID);
            }
            mStreamID = mSoundPool.play(soundID, 1.0f, 1.0f, 1, 0, 1.0f);
            Toast.makeText(this, animalSound, Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Звук не загружен", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Освобождение ресурсов
     */
    private void releaseSoundPool() {
        if (mSoundPool != null) {
            mSoundPool.release();
            mSoundPool = null;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mSoundPool == null) {
            initSoundPool();
            loadSounds();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mSoundPool != null) {
            mSoundPool.autoPause();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        releaseSoundPool();
    }
}